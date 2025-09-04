package com.topos.esim.service.chain;

/**
 * 改成直接查询交易回执，用线程池和队列来处理受关注的交易的回执。
 * refer to:  com.topos.esim.service.ChainTransactionService
 */

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.TimeUtils;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.Network;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrdersResultNotify;
import com.topos.esim.dao.mapper.OrdersMapper;
import com.topos.esim.service.NetworkService;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.chain.event.ContractOrderCanceled;
import com.topos.esim.service.chain.event.ContractOrderCompleted;
import com.topos.esim.service.chain.event.ContractOrderCreated;
import com.topos.esim.service.chain.util.Web3jClient;
import lombok.extern.slf4j.Slf4j;
import net.osslabz.evm.abi.decoder.AbiDecoder;
import net.osslabz.evm.abi.decoder.DecodedFunctionCall;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.core.methods.response.EthBlock;
import org.web3j.protocol.core.methods.response.Transaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@Deprecated
public class TxLogProcessService {

    @Resource
    private Web3jClient web3jClient;



    @Resource
    private NotifyService notifyService;


    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private OrdersMapper orderMapper;

    @Resource
    NetworkService networkService;

    @Resource
    private AbiDecoder abiDecoder;


    private final List<Orders> updatedOrderCache = new ArrayList<>();


    private final List<OrdersResultNotify> ordersResultNotifyCache = new ArrayList<>();

    private final static String createMethod = "0x57013c33";
    private final static String settleMethod = "0xfae8c029";
    private final static String refundMethod = "0xc4d252f5";

    //bytes4(keccak256("Error(string)"))
    private final static String Error_Selector = "0x08c379a0";

    @Autowired
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Autowired
    private TransactionDefinition transactionDefinition;
    @Autowired
    private OrderService orderService;





    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(Integer networkId, EthBlock.Block block) {

        long blockNumber = block.getNumber().longValue();

        log.debug("process blockNumber:{}, blockHash:{}, blockTimestamp:{}, txCounts:{}", blockNumber, block.getHash(), block.getTimestamp().toString(), block.getTransactions().size());

        Date blockTime = TimeUtils.changeBigIntegerTimeToDate(block.getTimestamp().longValue());

        // 交易分析
        if (block.getTransactions().isEmpty()) {
            return;
        }

        cacheClean();

        Network network = web3jClient.getNetworkMap().get(networkId);

        //遍历区块交易中的相关事件
        block.getTransactions().forEach(transactionObject -> {
            Transaction transaction = (EthBlock.TransactionObject) transactionObject.get();

            //忽略不是充值合约的交易
            if(!network.getTopupContract().equalsIgnoreCase(transaction.getTo())){
                return;
            }


            log.debug("process blockNumber:{}, blockHash:{}, blockTime:{}, transaction hash:{}, from:{}, to:{}", blockNumber, block.getHash(), blockTime, transaction.getHash(), transaction.getFrom(), transaction.getTo());

            //有交易，必须拿到交易收据
            /*Optional<TransactionReceipt> transactionReceiptOptional = Optional.empty();
            do {
                try {
                    transactionReceiptOptional = web3jClient.getTransactionReceipt(networkId, transaction.getHash());
                }catch (Exception e){
                    try {
                        TimeUnit.SECONDS.sleep(2);
                    } catch (InterruptedException ex) {
                        log.error("time sleep interrupted", ex);
                    }
                    log.error("get transaction receipt error", e);
                }
            }while (transactionReceiptOptional.isEmpty());*/


            //web3jClient封装了retry
            Optional<TransactionReceipt> transactionReceiptOptional = web3jClient.getTransactionReceipt(networkId, transaction.getHash());


            if(transactionReceiptOptional.isPresent()){
                TransactionReceipt transactionReceipt = transactionReceiptOptional.get();

                log.debug("process transactionReceipt, txHash:{}, txInput:{}", transaction.getHash(), transaction.getInput());

                String method=null;
                String inputData = transaction.getInput();
                try {
                    //有可能是proxy合约的方法调用，也会发到impl合约地址上
                    //这里用间的捕捉异常方式跳过。也可以先监听感兴趣的事件，然后再根据事件分辨出是哪个方法
                    DecodedFunctionCall decodedFunctionCall = abiDecoder.decodeFunctionCall(inputData);
                    method =  decodedFunctionCall.getName().toLowerCase();
                } catch (Throwable e){
                    log.warn("the transaction maybe sent to proxy", e);

                }

                if (StringUtils.isEmpty(method)) {
                    return;
                }

                log.debug("contract method: {}", method);
                //String method =  transaction.getInput().substring(0,10);
                Orders order = null;
                switch (method) {
                    //case createMethod:
                    case "create":
                        log.debug("监听到链上下单交易回执, txHash:{}", transaction.getHash());
                        order = orderService.checkByCreateTxHash(transaction.getHash());
                        if(order.getStatus() != Orders.Status.INIT){
                            log.error("处理链上下单交易，而订单本地状态不是INIT");
                            throw new BizException("order status should be INTI to handle create transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCreated created = reusableStandardCollateralPaymentContract.getContractOrderCreatedEvent(transactionReceipt);

                            log.debug("链上下单交易成功, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(created));

                            order.setContractOrderId(created.getContractOrderId());
                            order.setStatus(Orders.Status.PREPAY_SUCCESS);
                            updatedOrderCache.add(order);

                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("链上下单交易失败, txHash:{}, reason:{}", transaction.getHash(), revertReason);

                            order.setCreateTxHash(transaction.getHash());
                            order.setStatus(Orders.Status.PREPAY_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000",""), 0 ,256));
                            updatedOrderCache.add(order);


                            //最终状态，需要通知客户端
                            OrdersResultNotify ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);

                            ordersResultNotifyCache.add(ordersResultNotify);
                        }
                        break;

                    //case settleMethod:
                    case "complete":
                        log.debug("监听到链上结算交易回执, txHash:{}", transaction.getHash());

                        order = orderService.checkBySettleTxHash(transaction.getHash());
                        if(order.getStatus() != Orders.Status.CALL_COMPLETE){
                            log.error("处理链上结算交易，而订单本地状态不是CALL_COMPLETE");
                            throw new BizException("order status should be CALL_COMPLETE to handle settle transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCompleted event = reusableStandardCollateralPaymentContract.getContractOrderCompletedEvent(transactionReceipt);
                            log.debug("链上结算交易成功, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(event));
                            order.setStatus(Orders.Status.COMPLETED);
                            updatedOrderCache.add(order);

                            //最终状态，需要通知客户端
                            OrdersResultNotify ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);

                            ordersResultNotifyCache.add(ordersResultNotify);

                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("链上结算交易失败, txHash:{}, reason:{}", transaction.getHash(), revertReason);

                            order.setStatus(Orders.Status.COMPLETE_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000",""), 0 ,256));
                            updatedOrderCache.add(order);
                        }
                        break;
                    //case refundMethod:
                    case "cancel":
                        log.debug("监听到链上退款交易回执, txHash:{} ", transaction.getHash());

                        order = orderService.checkByRefundTxHash(transaction.getHash());
                        if(order.getStatus() != Orders.Status.CALL_CANCEL){
                            log.error("处理链上退款结算交易，而订单本地状态不是CALL_CANCEL");
                            throw new BizException("order status should be CALL_CANCEL to handle refund transaction");
                        }

                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCanceled event = reusableStandardCollateralPaymentContract.getContractOrderCanceledEvent(transactionReceipt);
                            log.debug("链上退款交易成功, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(event));

                            order.setStatus(Orders.Status.CANCELED);
                            updatedOrderCache.add(order);

                            //最终状态，需要通知客户端
                            OrdersResultNotify ordersResultNotify = new OrdersResultNotify();
                            ordersResultNotify.setOrderId(order.getId());
                            ordersResultNotify.setType("order");
                            ordersResultNotify.setStatus(OrdersResultNotify.convertStatus(order.getStatus()));
                            ordersResultNotify.setNotifyResult(OrdersResultNotify.NotifyResult.TOBE);
                            ordersResultNotify.setRetryTimes(0);

                            ordersResultNotifyCache.add(ordersResultNotify);

                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("链上退款交易失败, txHash:{}, reason:{}", transaction.getHash(), revertReason);
                            order.setStatus(Orders.Status.CANCEL_FAIL);
                            order.setStatusDesc(StringUtils.substring(StringUtils.replace(revertReason, "\u0000",""), 0 ,256));
                            updatedOrderCache.add(order);
                        }
                        break;
                    default:
                        //DO NOTHING!
                }
            }else{
                log.warn("the transaction receipt is not found, txHash:{}", transaction.getHash());
            }
        });

        // 数据库持久
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);

        try {
            dbCommit(networkId, blockTime);

            networkService.updateSyncBlockNumber(network.getId(), blockNumber, blockNumber);
            log.debug("区块：{}事务提交", blockNumber);
            dataSourceTransactionManager.commit(transactionStatus);
            log.debug("区块：{}事务提交完成", blockNumber);
        }catch (Throwable e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            throw e;
        }

    }


    private void cacheClean() {
        updatedOrderCache.clear();
        ordersResultNotifyCache.clear();
    }


    private void dbCommit(Integer networkId, Date blockTime) {

        if (!updatedOrderCache.isEmpty()) {
            //新增用户订单（购买/赎回），需要处理用户统计/产品统计情况
            orderMapper.batchUpdate(updatedOrderCache);
        }


        if(!ordersResultNotifyCache.isEmpty()) {
            notifyService.insertBatch(ordersResultNotifyCache);
        }
    }

}
