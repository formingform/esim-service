package com.topos.esim.api.task;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.service.ChainTransactionService;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.TokenService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class CallbackContractTask {
    @Resource
    private OrderService orderService;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private TokenService tokenService;
    @Resource
    private NotifyService notifyService;

    @Resource
    private Web3jClient web3jClient;

    @Resource
    private ChainTransactionService chainTransactionService;

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;
    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private ThreadPoolTaskExecutor threadPoolExecutor;


    private CountDownLatch countDownLatch;

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    @Transactional
    public void callTopupContract() {

        log.debug("开始CallbackContractTask");
        //List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL, Orders.Status.COMPLETE_FAIL, Orders.Status.CANCEL_FAIL);
        //List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL);

        List<Orders> ordersList = orderService.listTopByStatus(systemConfig.getTaskBatchSize(), Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL);

        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());

        log.debug("一共有：{}条订单，供应商处理成功或者失败，需要回调充值合约", ordersList.size());

        if(ordersList.isEmpty()) {
            return;
        }

        StopWatch stopWatch = new StopWatch("CallbackContractTaskWatch");


        List<Orders> callCompleteSuccessList = new ArrayList<Orders>();
        List<Orders> callCancelSuccessList = new ArrayList<Orders>();
        List<ChainTransaction> chainTransactionList = new ArrayList<ChainTransaction>();
        List<OrdersResultNotify> ordersResultNotifyList = new ArrayList<>();

        countDownLatch = new CountDownLatch(ordersList.size());

        for(Orders orders : ordersList){
            try {
                stopWatch.start("to execute orderID:" + orders.getId());
                threadPoolExecutor.execute(new OrdersConsumer(orders));
                stopWatch.stop();
            } catch (java.util.concurrent.RejectedExecutionException e) {
                //如果任务被拒绝，则休息一段时间后，重新把此消息加入数据队列（不是任务队列）
                log.warn("线程池工作任务队列已满，当前回调合约的任务ordrId:{}被丢弃，并暂停向线程池工作队列提交新的任务", orders.getId());
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException ex) {
                    log.error(ex.getMessage(), ex);
                }

                //任务被丢弃，也需要countDown
                countDownLatch.countDown();
            }
            /*try {
                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus()) {

                    log.debug("调用合约结算方法, 订单id:{}", orders.getId());
                    Token token = tokenService.checkToken(orders.getCurrency());
                    BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();

                    String watchTask = "watchTask create orderID:" + orders.getId();
                    stopWatch.start(watchTask);
                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getId(), orders.getContractOrderId(), systemConfig.getOrderSettleRecipient(), tokenAmount);
                    stopWatch.stop();
                    log.debug("{} cost time {} ms\n", watchTask, stopWatch.getLastTaskTimeMillis());

                    orders.setStatus(Orders.Status.CALL_COMPLETE);
                    orders.setSettleTxHash(txHash);
                    callCompleteSuccessList.add(orders);

                    ChainTransaction chainTransaction = new ChainTransaction();
                    chainTransaction.setContract(network.getTopupContract());
                    chainTransaction.setMethod("complete");
                    chainTransaction.setTxHash(txHash);
                    chainTransactionList.add(chainTransaction);

                } else {
                    log.debug("调用合约退款方法，订单id:{}", orders.getId());
                    String watchTask = "watchTask cancel orderID:" + orders.getId();
                    String txHash = reusableStandardCollateralPaymentContract.cancel(orders.getContractOrderId());
                    stopWatch.stop();
                    log.debug("{} cost time {} ms\n", watchTask, stopWatch.getLastTaskTimeMillis());

                    orders.setStatus(Orders.Status.CALL_CANCEL);
                    orders.setRefundTxHash(txHash);
                    callCancelSuccessList.add(orders);

                    ChainTransaction chainTransaction = new ChainTransaction();
                    chainTransaction.setContract(network.getTopupContract());
                    chainTransaction.setMethod("cancel");
                    chainTransaction.setTxHash(txHash);
                    chainTransactionList.add(chainTransaction);

                    //退款状态，需要通知客户端
                    OrdersResultNotify ordersResultNotify = new OrdersResultNotify();
                    ordersResultNotify.setOrderId(orders.getId());
                    ordersResultNotify.setType("order");
                    ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(orders.getStatus()));
                    ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                    ordersResultNotify.setRetryTimes(0);

                    ordersResultNotifyList.add(ordersResultNotify);
                }
            }catch (Exception e){
                log.error("failed to callback esim topup contract", e);
            }*/
        }


        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


        log.debug(stopWatch.prettyPrint());

        //chainTransactionService.batchProcessAfterCallContract(callCompleteSuccessList, callCancelSuccessList, chainTransactionList, ordersResultNotifyList);
    }



    class OrdersConsumer implements Runnable {
        private final Orders orders;

        public OrdersConsumer(Orders orders) {
            this.orders = orders;
        }


        @Override
        public void run() {

            try {
                Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());

                StopWatch stopWatch = new StopWatch("CallbackContractTaskWatch-OrdersConsumer-Watch");

                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus()) {
                    log.debug("调用合约结算方法, 订单id:{}", orders.getId());
                    Token token = tokenService.checkToken(orders.getCurrency());
                    BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();

                    stopWatch.start("call contract complete");
                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getId(), orders.getContractOrderId(), systemConfig.getOrderSettleRecipient(), tokenAmount);
                    stopWatch.stop();

                    orders.setStatus(Orders.Status.CALL_COMPLETE);
                    orders.setSettleTxHash(txHash);


                    ChainTransaction chainTransaction = new ChainTransaction();
                    chainTransaction.setContract(network.getTopupContract());
                    chainTransaction.setMethod("complete");
                    chainTransaction.setTxHash(txHash);

                    stopWatch.start("update db");

                    saveProcessResult(orders, chainTransaction, null);
                    stopWatch.stop();

                } else {
                    log.debug("调用合约退款方法，订单id:{}", orders.getId());
                    stopWatch.start("call contract cancel");
                    String txHash = reusableStandardCollateralPaymentContract.cancel(orders.getContractOrderId());
                    stopWatch.stop();

                    orders.setStatus(Orders.Status.CALL_CANCEL);
                    orders.setRefundTxHash(txHash);


                    ChainTransaction chainTransaction = new ChainTransaction();
                    chainTransaction.setContract(network.getTopupContract());
                    chainTransaction.setMethod("cancel");
                    chainTransaction.setTxHash(txHash);


                    //退款状态，需要通知客户端
                    OrdersResultNotify ordersResultNotify = new OrdersResultNotify();
                    ordersResultNotify.setOrderId(orders.getId());
                    ordersResultNotify.setType("order");
                    ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(orders.getStatus()));
                    ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                    ordersResultNotify.setRetryTimes(0);

                    stopWatch.start("update db");
                    saveProcessResult(orders, chainTransaction, ordersResultNotify);
                    stopWatch.stop();

                }

                log.debug(stopWatch.prettyPrint());
            } finally {
                countDownLatch.countDown();
            }

        }
    }

    public void saveProcessResult(Orders orders, ChainTransaction chainTransaction, OrdersResultNotify ordersResultNotify) {
        // 数据库持久。
        // 线程内，需要自己事务管理。
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            chainTransactionService.processAfterCallContract(orders, chainTransaction, ordersResultNotify);
            dataSourceTransactionManager.commit(transactionStatus);

        } catch (Throwable e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            throw e;
        }
    }
}
