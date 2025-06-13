package com.topos.esim.api.task;


import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.RichOrders;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.TokenService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class OrderStatusNotifyTask {

    @Resource
    private OrderService orderService;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private NotifyService notifyService;

    @Resource
    private TokenService tokenService;

    @Scheduled(initialDelayString = "${OrderStatusNotifyTask.initDelay}", fixedDelayString = "${OrderStatusNotifyTask.fixedDelay}")
    public void push() {

        List<RichOrders> richOrdersList = notifyService.listRichOrderWithQrCodeAndLatestStatusToNotify();

          notifyService.notifyMerchant(richOrdersList);

        /*for (RichOrders richOrder : richOrdersList) {
            notifyService.notifyMerchant(richOrder);
        }*/
    }

}
