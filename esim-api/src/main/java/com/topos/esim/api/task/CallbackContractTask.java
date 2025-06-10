package com.topos.esim.api.task;

import com.topos.esim.common.SysConfig;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
    private SysConfig sysConfig;

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    public void callComplete() {

        log.debug("开始CallbackContractTask");
        List<Orders> ordersList = orderService.list4callbackContract();

        log.debug("一共有：{}充值结果需要回调充值合约", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> callCompleteSuccessList = new ArrayList<Orders>();
        List<Orders> callCancelSuccessList = new ArrayList<Orders>();
        for(Orders orders : ordersList){
            try {
                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus()) {
                    BigInteger tokenAmount = orders.getAmount().movePointRight(6).toBigInteger();
                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getContractOrderId(), sysConfig.getRecipient(), tokenAmount);
                    orders.setStatus(Orders.Status.CALL_COMPLETE);
                    orders.setSettleTxHash(txHash);
                    callCompleteSuccessList.add(orders);
                } else {
                    String txHash = reusableStandardCollateralPaymentContract.cancel(orders.getContractOrderId());
                    orders.setStatus(Orders.Status.CALL_CANCEL);
                    orders.setRefundTxHash(txHash);
                    callCancelSuccessList.add(orders);
                }
            }catch (Exception e){
                log.error("failed to callback esim topup contract", e);
            }
        }

        if(!callCompleteSuccessList.isEmpty()){
            orderService.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
        if(!callCancelSuccessList.isEmpty()){
            orderService.batchUpdate4callCancelSuccess(callCancelSuccessList);
        }
    }
}
