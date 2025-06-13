package com.topos.esim.api.task;

import com.topos.esim.api.utils.OpenApiConverter;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.GetSaleOrderStatusRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class QuerychannelTask {
    @Resource
    private OrderService orderService;

    @Resource
    private OpenApiService openApiService;

    @Scheduled(initialDelayString = "${QueryChannelTask.initDelay}", fixedDelayString = "${QueryChannelTask.fixedDelay}")
    public void queryChannel() {
        log.debug("开始QuerychannelTask");
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.SUBMIT_SUCCESS);

        log.debug("一共有：{}订单需要查询充值结果", ordersList.size());

        if(ordersList.isEmpty()){
           return;
        }

        List<String> orderIdList = ordersList.stream().map(order -> String.valueOf(order.getId())).toList();
        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref(orderIdList);

        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

        Pair<List<Orders>, List<OrderQrcode>>  pair =  OpenApiConverter.convertSaleOrder(saleOrderList);
        List<Orders> updateOrderList = pair.getLeft();
        List<OrderQrcode> orderQrcodeList = pair.getRight();

        if(!updateOrderList.isEmpty()){
            orderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
        }
    }
}
