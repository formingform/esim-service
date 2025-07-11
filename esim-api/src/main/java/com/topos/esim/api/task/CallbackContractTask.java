package com.topos.esim.api.task;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrdersResultNotify;
import com.topos.esim.dao.entity.Token;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.TokenService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
    @Autowired
    private NotifyService notifyService;

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    public void callComplete() {

        log.debug("开始CallbackContractTask");
        //List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL, Orders.Status.COMPLETE_FAIL, Orders.Status.CANCEL_FAIL);
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.RECHARGE_SUCCESS, Orders.Status.RECHARGE_FAIL);



        log.debug("一共有：{}条订单，供应商处理成功或者失败，需要回调充值合约", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> callCompleteSuccessList = new ArrayList<Orders>();
        List<Orders> callCancelSuccessList = new ArrayList<Orders>();

        List<OrdersResultNotify> ordersResultNotifyList = new ArrayList<>();

        for(Orders orders : ordersList){
            try {
                if (Orders.Status.RECHARGE_SUCCESS == orders.getStatus()) {

                    log.debug("调用合约结算方法, 订单id:{}", orders.getId());
                    Token token = tokenService.checkToken(orders.getCurrency());
                    BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();

                    String txHash = reusableStandardCollateralPaymentContract.complete(orders.getContractOrderId(), systemConfig.getOrderSettleRecipient(), tokenAmount);

                    orders.setStatus(Orders.Status.CALL_COMPLETE);
                    orders.setSettleTxHash(txHash);
                    callCompleteSuccessList.add(orders);
                } else {
                    log.debug("调用合约退款方法，订单id:{}", orders.getId());
                    String txHash = reusableStandardCollateralPaymentContract.cancel(orders.getContractOrderId());

                    orders.setStatus(Orders.Status.CALL_CANCEL);
                    orders.setRefundTxHash(txHash);
                    callCancelSuccessList.add(orders);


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

        if(!callCompleteSuccessList.isEmpty()){
            orderService.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
        if(!callCancelSuccessList.isEmpty()){
            orderService.batchUpdate4callCancelSuccess(callCancelSuccessList);
        }
        if(!ordersResultNotifyList.isEmpty()){
            notifyService.insertBatch(ordersResultNotifyList);
        }
    }
}
