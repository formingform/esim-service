package com.topos.esim.api.task;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.Token;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.TokenService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
    private SystemConfig systemConfig;

    @Resource
    private TokenService tokenService;

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    public void callComplete() {

        log.debug("开始CallbackContractTask");
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL, Orders.Status.COMPLETE_FAIL, Orders.Status.CANCEL_FAIL);

        log.debug("一共有：{}充值结果需要回调充值合约", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> callCompleteSuccessList = new ArrayList<Orders>();
        List<Orders> callCancelSuccessList = new ArrayList<Orders>();
        for(Orders orders : ordersList){
            try {
                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus() || Orders.Status.COMPLETE_FAIL == orders.getStatus()) {
                    if(Orders.Status.COMPLETE_FAIL == orders.getStatus() && StringUtils.containsAnyIgnoreCase("order was expired")){
                        //超时的不重新结算
                        continue;
                    }

                    Token token = tokenService.checkToken(orders.getCurrency());
                    BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();

                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getContractOrderId(), systemConfig.getOrderSettleRecipient(), tokenAmount);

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
