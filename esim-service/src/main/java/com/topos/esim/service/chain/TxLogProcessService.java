package com.topos.esim.service.chain;


import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.JsonUtils;
import com.topos.esim.common.SysConfig;
import com.topos.esim.common.TimeUtils;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.dao.entity.Network;
import com.topos.esim.dao.mapper.EsimOrderMapper;
import com.topos.esim.service.Metadata;
import com.topos.esim.service.NetworkService;
import com.topos.esim.service.NotifyService;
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
public class TxLogProcessService {

    @Resource
    private Web3jClient web3jClient;



    @Resource
    private NotifyService notifyService;


    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private EsimOrderMapper simOrderMapper;

    @Resource
    NetworkService networkService;
    @Resource
    private SysConfig sysConfig;

    @Resource
    private KmsConfig kmsConfig;

    @Resource
    private AbiDecoder abiDecoder;


    private final List<EsimOrder> createdCache = new ArrayList<>();
    private final List<EsimOrder> createFailCache = new ArrayList<>();
    private final List<EsimOrder> completedCache = new ArrayList<>();
    private final List<EsimOrder> completeFailCache = new ArrayList<>();
    private final List<EsimOrder> canceledCache = new ArrayList<>();
    private final List<EsimOrder> cancelFailCache = new ArrayList<>();

    private final static String createMethod = "0x57013c33";
    private final static String settleMethod = "0xfae8c029";
    private final static String refundMethod = "0xc4d252f5";



    @Autowired
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Autowired
    private TransactionDefinition transactionDefinition;

    /*@Autowired
    private EsimOrderMapper esimOrderMapper;*/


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

            int retry = 0;
            Optional<TransactionReceipt> transactionReceiptOptional;
            do {
                transactionReceiptOptional = web3jClient.getTransactionReceipt(networkId, transaction.getHash());
                try {
                    TimeUnit.SECONDS.sleep(1);
                } catch (InterruptedException e) {
                    log.error("time sleep interrupted", e);
                }
                retry++;

            }while (transactionReceiptOptional.isEmpty() && retry < 5);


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
                switch (method) {
                    //case createMethod:
                    case "create":
                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCreated created = reusableStandardCollateralPaymentContract.getContractOrderCreatedEvent(transactionReceipt);

                            log.debug("监听到链上充值下单的事件, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(created));
                            EsimOrder order = new EsimOrder();

                            Long orderId;
                            if(JsonUtils.isValid(created.getMetadata())){
                                Metadata metadata = JSON.parseObject(created.getMetadata(), Metadata.class);
                                orderId = metadata.getOrderId();
                            }else{
                                orderId = Long.parseLong(created.getMetadata());
                            }

                            order.setId(orderId);
                            order.setContractOrderId(created.getContractOrderId());
                            order.setStatus(EsimOrder.Status.PREPAID);
                            createdCache.add(order);

                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("create order failed, txHash:{}, reason:{}", transaction.getHash(), revertReason);
                            EsimOrder order = new EsimOrder();
                            order.setCreateTxHash(transaction.getHash());
                            order.setStatus(EsimOrder.Status.PREPAY_FAIL);
                            createFailCache.add(order);
                        }
                        break;

                    //case settleMethod:
                    case "complete":
                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCompleted event = reusableStandardCollateralPaymentContract.getContractOrderCompletedEvent(transactionReceipt);

                            log.debug("监听到链上结算事件, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(event));
                            EsimOrder order = new EsimOrder();
                            order.setContractOrderId(event.getContractOrderId());
                            order.setSettleTxHash(transaction.getHash());
                            order.setStatus(EsimOrder.Status.COMPLETED);
                            completedCache.add(order);

                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("complete order failed, txHash:{}, reason:{}", transaction.getHash(), revertReason);

                            EsimOrder order = new EsimOrder();
                            order.setSettleTxHash(transaction.getHash());

                            /*if(revertReason.indexOf("payment: the order was expired")> 0){
                                EsimOrder originOrder  = esimOrderMapper.findBySettleTxHash(transaction.getHash());
                                if(originOrder == null){
                                    log.error("can't find order by settleTxHash:{}", transaction.getHash());
                                }
                                try {
                                    String refundTxHash = reusableStandardCollateralPaymentContract.cancel(originOrder.getContractOrderId());
                                    order.setStatus(EsimOrder.Status.CALL_CANCEL);
                                    order.setRefundTxHash(refundTxHash);
                                }catch (Exception e){
                                    log.error("failed to callback esim topup contract while settlement is expired", e);
                                }

                            }else{*/
                                order.setStatus(EsimOrder.Status.COMPLETE_FAIL);
                            //}
                            completeFailCache.add(order);
                        }
                        break;
                    //case refundMethod:
                    case "cancel":
                        if (transactionReceipt.isStatusOK()) {
                            ContractOrderCanceled event = reusableStandardCollateralPaymentContract.getContractOrderCanceledEvent(transactionReceipt);
                            log.debug("监听到链上退款事件, txHash:{}, event:{}", transaction.getHash(), JSON.toJSONString(event));
                            EsimOrder order = new EsimOrder();
                            order.setContractOrderId(event.getContractOrderId());
                            order.setRefundTxHash(transaction.getHash());
                            order.setStatus(EsimOrder.Status.CANCELED);
                            canceledCache.add(order);
                        }else{
                            String revertReason = web3jClient.getRevertReason(networkId, transactionReceipt, transaction.getInput());
                            log.error("cancel order failed, txHash:{}, reason:{}", transaction.getHash(), revertReason);
                            EsimOrder order = new EsimOrder();
                            order.setRefundTxHash(transaction.getHash());
                            order.setStatus(EsimOrder.Status.CANCEL_FAIL);
                            cancelFailCache.add(order);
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

            // 通知:
            List<String> finishSuccessContractOrderIdList = new ArrayList<>(completedCache.stream().map(EsimOrder::getContractOrderId).toList());
            finishSuccessContractOrderIdList.addAll(canceledCache.stream().map(EsimOrder::getContractOrderId).toList());

            List<String> prepayFailTxHashList = new ArrayList<>(createFailCache.stream().map(EsimOrder::getCreateTxHash).toList());
            List<String> settleFailTxHashList = new ArrayList<>(completeFailCache.stream().map(EsimOrder::getSettleTxHash).toList());
            List<String> refundFailTxHashList = new ArrayList<>(cancelFailCache.stream().map(EsimOrder::getRefundTxHash).toList());
            notifyService.notifyCaller(finishSuccessContractOrderIdList, prepayFailTxHashList, settleFailTxHashList, refundFailTxHashList);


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
        createdCache.clear();
        createFailCache.clear();
        completedCache.clear();
        completeFailCache.clear();
        canceledCache.clear();
        cancelFailCache.clear();
    }


    private void dbCommit(Integer networkId, Date blockTime) {

        if (!createdCache.isEmpty()) {
            simOrderMapper.batchUpdate4prepaid(createdCache);
        }

        if (!createFailCache.isEmpty()) {
            simOrderMapper.batchUpdate4prepayFail(createFailCache);
        }

        if (!completedCache.isEmpty()) {
            //新增用户订单（购买/赎回），需要处理用户统计/产品统计情况
            simOrderMapper.batchUpdate4completed(completedCache);
        }

        if (!completeFailCache.isEmpty()) {
            //新增用户订单（购买/赎回），需要处理用户统计/产品统计情况
            simOrderMapper.batchUpdate4completeFail(completeFailCache);
        }

        if (!canceledCache.isEmpty()) {
            //新增用户订单（购买/赎回），需要处理用户统计/产品统计情况
            simOrderMapper.batchUpdate4canceled(canceledCache);
        }

        if (!cancelFailCache.isEmpty()) {
            //新增用户订单（购买/赎回），需要处理用户统计/产品统计情况
            simOrderMapper.batchUpdate4cancelFail(cancelFailCache);
        }
    }



}
