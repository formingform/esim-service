package com.topos.esim.service;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.ChainTransaction;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrdersResultNotify;
import com.topos.esim.dao.mapper.ChainTransactionMapper;
import com.topos.esim.dao.mapper.OrdersResultNotifyMapper;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.event.ContractOrderCanceled;
import com.topos.esim.service.chain.event.ContractOrderCompleted;
import com.topos.esim.service.chain.event.ContractOrderCreated;
import com.topos.esim.service.chain.util.Web3jClient;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;

@Service
@Configurable
@Slf4j
public class ChainTransactionService {
    @Resource
    private Web3jClient web3jClient;
    @Resource
    private SystemConfig systemConfig;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private OrderService orderService;
    @Resource
    private ChainTransactionMapper chainTransactionMapper;

    @Resource
    private NotifyService notifyService;

    private LinkedBlockingQueue<ChainTransaction> chainTransactionQueue = null;

    // 线程池核心参数配置
    /*@Value("${system.config.query_tx_receipt_thread_pool.core_pool_size:2}")
    private int corePoolSize;

    @Value("${system.config.query_tx_receipt_thread_pool.max_pool_size:5}")
    private int maxPoolSize;

    @Value("${system.config.query_tx_receipt_thread_pool.keep_alive_time:600}")
    private long keepAliveTime;

    @Value("${system.config.query_tx_receipt_thread_pool.task_queue_capacity:100}")
    private int taskQueueCapacity;*/


    @Transactional
    public void insertTransaction(String contract, String method, String txHash) {
        ChainTransaction chainTransaction = new ChainTransaction();
        chainTransaction.setContract(contract);
        chainTransaction.setMethod(method);
        chainTransaction.setTxHash(txHash);
        chainTransactionMapper.insert(chainTransaction);

        log.debug("add item to chainTransactionQueue");
        chainTransactionQueue.add(chainTransaction);

    }

    public void insertTransaction(ChainTransaction chainTransaction) {
        chainTransactionMapper.insert(chainTransaction);
        log.debug("add item to chainTransactionQueue");
        chainTransactionQueue.add(chainTransaction);

    }


    @Transactional
    public void insertBatch(List<ChainTransaction> chainTransactionList) {
        if(CollectionUtils.isNotEmpty(chainTransactionList)){
            chainTransactionMapper.insertBatch(chainTransactionList);

            log.debug("add item to chainTransactionQueue");
            chainTransactionQueue.addAll(chainTransactionList);
        }
    }

    @Resource
    private OrdersResultNotifyMapper ordersResultNotifyMapper;
    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;
    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private ThreadPoolTaskExecutor threadPoolExecutor;
    /**
     * 初始化 chainTransactionQueue，里面是待查询回执的交易。此数据有两个来源：
     * 1. 系统启动时，从表chain_transaction中加载未处理回执的合约交易，
     * 2. 系统运行过程中，新增的合约交易
     *
     * 处理完后，需要更新表： orders, chain_transaction的记录，并根据结果，新增orders_result_notify表记录
     * TransactionDispatcher, 是个独立线程，负责从queue中阻塞式的读取数据，并新建一个ChainTransactionConsumer并提交到线程池中处理
     */
    public void initChainTransactionQueue() {
        //无界队列， add/put/offer都可以用
        List<ChainTransaction> ChainTransactionList = chainTransactionMapper.listNoResult();
        chainTransactionQueue = new LinkedBlockingQueue<>();
        chainTransactionQueue.addAll(ChainTransactionList);

        // 创建自定义线程工厂，设置线程名称前缀
        /*ThreadFactory threadFactory = new ThreadFactory() {
            private final ThreadGroup group = new ThreadGroup("chain-tx-Group");
            private int threadNumber = 0;

            @Override
            public Thread newThread(@NotNull Runnable r) {
                Thread t = new Thread(group, r, "chain-tx-Consumer-" + (threadNumber++), 0);
                if (t.isDaemon()) {
                    t.setDaemon(false);
                }
                if (t.getPriority() != Thread.NORM_PRIORITY) {
                    t.setPriority(Thread.NORM_PRIORITY);
                }
                return t;
            }
        };*/

       /* // 创建线程池
        threadPoolExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveTime,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(taskQueueCapacity),
                threadFactory,
                new ThreadPoolExecutor.AbortPolicy() //这是默认的拒绝策略。当任务被拒绝时，会抛出RejectedExecutionException异常
        );*/

        // 允许核心线程超时退出
        //threadPoolExecutor.allowCoreThreadTimeOut(true);

        //启动消费线程
        this.startChainTransactionDispatcher();
    }

    public void startChainTransactionDispatcher() {
        //单独一个线程，因为此线程需要从queue阻塞地读取数据，
        new Thread(new TransactionDispatcher()).start();
    }


    class TransactionDispatcher implements Runnable {
        @Override
        public void run() {
            ChainTransaction message = null;
            while (true) {
                try {
                    // 从队列中取出消息，如果队列为空会阻塞
                    message = chainTransactionQueue.take();
                    log.debug("从queue中得到ChainTransaction:{}, 提交到线程池查询交易回执", JSON.toJSONString(message));
                    //交给线程池中线程处理
                    threadPoolExecutor.execute(new ChainTransactionConsumer(message));
                } catch (java.util.concurrent.RejectedExecutionException e) {
                    //如果任务被拒绝，则休息一段时间后，重新把此消息加入数据队列（不是任务队列）
                    log.warn("线程池工作任务队列已满，暂停dispatcher，重新提交到queue中");
                    try {
                        TimeUnit.SECONDS.sleep(1);
                    } catch (InterruptedException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                    chainTransactionQueue.add(message);
                } catch (InterruptedException e) {
                    log.error("chain transaction consumer interrupted", e);
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("chain transaction consumer error", e);
                }
            }
        }
    }

    @Getter
    class ChainTransactionConsumer implements Runnable {
        private final ChainTransaction chainTransaction;

        public ChainTransactionConsumer(ChainTransaction chainTransaction) {
            this.chainTransaction = chainTransaction;
        }

        public void run() {
            String txHash = chainTransaction.getTxHash();
            String txMethod = chainTransaction.getMethod();

            log.debug("从链上查询交易回执, txMethod:{}, txHash:{}", txMethod, txHash);
            Optional<TransactionReceipt> transactionReceiptOptional = web3jClient.waitTransactionReceipt(systemConfig.getNetworkId(), chainTransaction.getTxHash());

            if (transactionReceiptOptional.isPresent()) {
                TransactionReceipt transactionReceipt = transactionReceiptOptional.get();

                log.debug("从链上查询交易回执, txMethod:{}, txHash:{}, 交易结果是否成功:{}", txMethod, txHash, transactionReceipt.isStatusOK());

                //处理结果
                OrdersResultNotify ordersResultNotify = null;

                Orders order = null;
                switch (txMethod) {
                    //case createMethod:
                    case "create":
                        log.debug("处理create交易回执, txHash:{}", txHash);
                        order = orderService.checkByCreateTxHash(txHash);
                        if (order.getStatus() != Orders.Status.INIT) {
                            log.error("处理链上下单交易，而订单本地状态不是INIT");
                            throw new BizException("order status should be INTI to handle create transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCreated created = reusableStandardCollateralPaymentContract.getContractOrderCreatedEvent(transactionReceipt);

                            log.debug("链上下单交易成功, txHash:{}, event:{}", txHash, JSON.toJSONString(created));

                            order.setContractOrderId(created.getContractOrderId());
                            order.setStatus(Orders.Status.PREPAY_SUCCESS);

                            chainTransaction.setStatus(ChainTransaction.Status.SUCCESS);

                        } else {
                            String revertReason = web3jClient.getRevertReason(systemConfig.getNetworkId(), txHash);
                            log.error("链上下单交易失败, txHash:{}, reason:{}", txHash, revertReason);

                            order.setCreateTxHash(txHash);
                            order.setStatus(Orders.Status.PREPAY_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000", ""), 0, 256));
                            orderService.update(order);

                            chainTransaction.setStatus(ChainTransaction.Status.FAIL);
                            chainTransaction.setStatusDesc(order.getStatusDesc());

                            //最终状态，需要通知客户端
                            ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);
                        }
                        break;

                    //case settleMethod:
                    case "complete":
                        log.debug("处理complete交易回执, txHash:{}", txHash);

                        order = orderService.checkBySettleTxHash(txHash);
                        if (order.getStatus() != Orders.Status.CALL_COMPLETE) {
                            log.error("处理链上结算交易，而订单本地状态不是CALL_COMPLETE");
                            throw new BizException("order status should be CALL_COMPLETE to handle settle transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCompleted event = reusableStandardCollateralPaymentContract.getContractOrderCompletedEvent(transactionReceipt);
                            log.debug("链上结算交易成功, txHash:{}, event:{}", txHash, JSON.toJSONString(event));
                            order.setStatus(Orders.Status.COMPLETED);

                            chainTransaction.setStatus(ChainTransaction.Status.SUCCESS);

                            //最终状态，需要通知客户端
                            ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);

                        } else {
                            String revertReason = web3jClient.getRevertReason(systemConfig.getNetworkId(), txHash);
                            log.error("链上结算交易失败, txHash:{}, reason:{}", txHash, revertReason);

                            order.setStatus(Orders.Status.COMPLETE_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000", ""), 0, 256));

                            chainTransaction.setStatus(ChainTransaction.Status.FAIL);
                            chainTransaction.setStatusDesc(order.getStatusDesc());
                        }
                        break;
                    //case refundMethod:
                    case "cancel":
                        log.debug("处理cancel交易回执, txHash:{}", txHash);

                        order = orderService.checkByRefundTxHash(txHash);
                        if (order.getStatus() != Orders.Status.CALL_CANCEL) {
                            log.error("处理链上退款结算交易，而订单本地状态不是CALL_CANCEL");
                            throw new BizException("order status should be CALL_CANCEL to handle refund transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCanceled event = reusableStandardCollateralPaymentContract.getContractOrderCanceledEvent(transactionReceipt);
                            log.debug("链上退款交易成功, txHash:{}, event:{}", txHash, JSON.toJSONString(event));

                            order.setStatus(Orders.Status.CANCELED);
                            chainTransaction.setStatus(ChainTransaction.Status.SUCCESS);

                            //最终状态，需要通知客户端
                            ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);
                        } else {
                            String revertReason = web3jClient.getRevertReason(systemConfig.getNetworkId(), txHash);
                            log.error("链上退款交易失败, txHash:{}, reason:{}", txHash, revertReason);

                            order.setStatus(Orders.Status.CANCEL_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000", ""), 0, 256));

                            chainTransaction.setStatus(ChainTransaction.Status.FAIL);
                            chainTransaction.setStatusDesc(order.getStatusDesc());
                        }
                        break;
                    default:
                        //DO NOTHING!
                }
                saveTxResult(order, chainTransaction, ordersResultNotify);
            }
        }
    }



    public void saveTxResult(Orders orders, ChainTransaction chainTransaction, OrdersResultNotify ordersResultNotify) {
        // 数据库持久。
        // 线程内，需要自己事务管理。
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {

            /*orderService.update(orders);
            chainTransactionMapper.updateByTxHash(chainTransaction);
            if (ordersResultNotify != null) {
                ordersResultNotifyMapper.insert(ordersResultNotify);
            }*/

            processAfterGetTxReceipt(orders, chainTransaction, ordersResultNotify);
            dataSourceTransactionManager.commit(transactionStatus);

        } catch (Throwable e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            throw e;
        }
    }


    public void processAfterGetTxReceipt(Orders orders, ChainTransaction chainTransaction, OrdersResultNotify ordersResultNotify) {
        orderService.update(orders);

        if(chainTransaction != null){
            chainTransactionMapper.updateByTxHash(chainTransaction);
        }
        if(ordersResultNotify!=null){
            notifyService.insert(ordersResultNotify);
        }

    }



    public void processAfterCallContract(Orders orders, ChainTransaction chainTransaction, OrdersResultNotify ordersResultNotify) {
        orderService.update(orders);

        if(chainTransaction != null){
            this.insertTransaction(chainTransaction);
        }

        if(ordersResultNotify!=null){
            notifyService.insert(ordersResultNotify);
        }

    }


    @Transactional
    public void batchProcessAfterCallContract(List<Orders> callCompleteSuccessList, List<Orders> callCancelSuccessList, List<ChainTransaction> chainTransactionList, List<OrdersResultNotify> ordersResultNotifyList) {
        orderService.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        orderService.batchUpdate4callCancelSuccess(callCancelSuccessList);
        this.insertBatch(chainTransactionList);
        notifyService.insertBatch(ordersResultNotifyList);
    }
}


