package com.topos.esim.api.task;

import com.topos.esim.service.openapi.OpenApiConverter;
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
import java.util.stream.Collectors;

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
        List<Orders> submitSuccessOrdersList = orderService.listByStatus(Orders.Status.SUBMIT_SUCCESS);
        log.debug("一共有：{}提交成功的订单需要查询充值结果", submitSuccessOrdersList.size());

        if(!submitSuccessOrdersList.isEmpty()) {

            List<String> orderIdList = submitSuccessOrdersList.stream().map(order -> String.valueOf(order.getId())).toList();
            GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
            request.setCustomer_order_ref(orderIdList);


            //这里返回的订单数量，应该和我们查询的orderIdList数量一致
            List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

            //返回有最终结果的订单，以及成功的二维码
            Pair<List<Orders>, List<OrderQrcode>> pair = OpenApiConverter.convertSaleOrder(saleOrderList);
            List<Orders> updateOrderList = pair.getLeft();
            List<OrderQrcode> orderQrcodeList = pair.getRight();

            if (!updateOrderList.isEmpty()) {
                orderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
            }
        }

        List<Orders> submitFaiedOrdersList = orderService.listByStatus(Orders.Status.SUBMIT_FAIL);
        log.debug("一共有：{}提交失败的订单需要查询充值结果", submitFaiedOrdersList.size());
        if(!submitFaiedOrdersList.isEmpty()) {

            // 这个返回的是read only的list
            // List<String> orderIdList = submitFaiedOrdersList.stream().map(order -> String.valueOf(order.getId())).toList();
            // 这个返回的是常用的ArrayList
            List<String> requestOrderIdList = submitFaiedOrdersList.stream().map(order -> String.valueOf(order.getId())).collect(Collectors.toList());
            GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
            request.setCustomer_order_ref(requestOrderIdList);

            //这里返回的订单数量，可能和和我们查询的orderIdList数量不一致
            List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

            //有响应的idList，没有响应的ID，都认为是提交失败（供应商没有收到订单）
            List<String> responsedOrderIdList = saleOrderList.stream().map(order -> String.valueOf(order.getCustomer_order_ref())).collect(Collectors.toList());

            //返回有最终结果的订单，以及成功的二维码
            Pair<List<Orders>, List<OrderQrcode>> pair = OpenApiConverter.convertSaleOrder(saleOrderList);
            List<Orders> updateOrderList = pair.getLeft();
            List<OrderQrcode> orderQrcodeList = pair.getRight();

            if (!updateOrderList.isEmpty()) {
                orderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
            }

            //没返回的都是提交失败的
            requestOrderIdList.removeAll(responsedOrderIdList);
            List<Long> rechargeFailOrderIdList = requestOrderIdList.stream().map(Long::parseLong).toList();
            orderService.batchUpdate4rechargeFail(rechargeFailOrderIdList);
        }

    }
}
