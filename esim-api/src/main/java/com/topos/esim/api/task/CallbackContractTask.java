package com.topos.esim.api.task;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.service.ChainTransactionService;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.TokenService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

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

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    @Transactional
    public void callTopupContract() {

        log.debug("开始CallbackContractTask");
        //List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL, Orders.Status.COMPLETE_FAIL, Orders.Status.CANCEL_FAIL);
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL);

        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());

        log.debug("一共有：{}条订单，供应商处理成功或者失败，需要回调充值合约", ordersList.size());


        StopWatch stopWatch = new StopWatch("CallbackContractTask");

        if(ordersList.isEmpty()) {
            return;
        }


        List<Orders> callCompleteSuccessList = new ArrayList<Orders>();
        List<Orders> callCancelSuccessList = new ArrayList<Orders>();
        List<ChainTransaction> chainTransactionList = new ArrayList<ChainTransaction>();
        List<OrdersResultNotify> ordersResultNotifyList = new ArrayList<>();


        for(Orders orders : ordersList){
            try {
                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus()) {

                    log.debug("调用合约结算方法, 订单id:{}", orders.getId());
                    Token token = tokenService.checkToken(orders.getCurrency());
                    BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();


                    String watchTask = "watchTask create orderID:" + orders.getId();
                    stopWatch.start(watchTask);
                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getContractOrderId(), systemConfig.getOrderSettleRecipient(), tokenAmount);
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
            }
        }

        log.debug(stopWatch.prettyPrint());

        orderService.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        orderService.batchUpdate4callCancelSuccess(callCancelSuccessList);
        chainTransactionService.insertBatch(chainTransactionList);
        notifyService.insertBatch(ordersResultNotifyList);
    }
}
