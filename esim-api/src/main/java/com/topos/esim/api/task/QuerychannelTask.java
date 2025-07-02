package com.topos.esim.api.task;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.FaultyOrders;
import com.topos.esim.service.openapi.OpenApiConverter;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.GetSaleOrderStatusRequest;
import com.topos.esim.service.openapi.response.SaleOrder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class QuerychannelTask {
    @Resource
    private OrderService orderService;

    @Resource
    private OpenApiService openApiService;

    @Resource
    private SystemConfig systemConfig;

    @Scheduled(initialDelayString = "${QueryChannelTask.initDelay}", fixedDelayString = "${QueryChannelTask.fixedDelay}")
    public void queryChannel() {
        log.debug("开始QueryChannelTask");
        List<Orders> queryOrdersList = orderService.listToQuerySupplier(systemConfig.getQuerySupplierMaxTimes(), Orders.Status.SUBMIT_SUCCESS, Orders.Status.SUBMIT_FAIL);
        log.debug("一共有：{}订单，需要从供应商处查询充值结果", queryOrdersList.size());

        if(!queryOrdersList.isEmpty()) {
            Map<String, Orders> ordersMap =  queryOrdersList.stream().collect(Collectors.toMap(Orders::getOrderRef,each->each,(value1, value2) -> value1));

            List<String> orderRefList = queryOrdersList.stream().map(Orders::getOrderRef).toList();
            log.debug("需要查询的本地订单ref:{}", JSON.toJSONString(orderRefList));
            GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
            request.setCustomer_order_ref(orderRefList);

            //这里返回的订单数量，应该和我们查询的orderIdList数量一致
            List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

            //返回有响应的订单
            //List<Long> responseOrderIdList = saleOrderList.stream().map(order -> Long.parseLong(order.getCustomer_order_ref())).toList();
            Set<String> responseOrderRefSet= saleOrderList.stream().map(SaleOrder::getCustomer_order_ref).collect(Collectors.toSet());
            log.debug("从供应商处查询返回的订单ref:{}", JSON.toJSONString(responseOrderRefSet));


            //返回有最终结果的订单，以及成功的二维码
            Triple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>> triple = OpenApiConverter.convertSaleOrder(saleOrderList, ordersMap);
            List<Orders> confirmedOrderList = triple.getLeft();
            List<OrderQrcode> confirmedOrderQrcodeList = triple.getRight();
            List<FaultyOrders> faultyOrdersList = triple.getMiddle();

            if (CollectionUtils.isNotEmpty(confirmedOrderList)) {
                Set<Long> confirmedOrderIdSet = confirmedOrderList.stream().map(Orders::getId).collect(Collectors.toSet());
                log.debug("从供应商处查询，得到确切状态的订单ID:{}", JSON.toJSONString(confirmedOrderIdSet));
                orderService.batchUpdate4rechargeQuerySupplierResult(confirmedOrderList, confirmedOrderQrcodeList);

                //确切状态的订单ID，并没有包含所有查询订单
                queryOrdersList.removeIf(cur -> confirmedOrderIdSet.contains(cur.getId()));

            }

            if(CollectionUtils.isNotEmpty(queryOrdersList)) {
                log.debug("从供应商处查询，没有得到确切状态的订单数量：{}", queryOrdersList.size());
                orderService.updateQuerySupplierTimes(queryOrdersList);
            }

            if(CollectionUtils.isNotEmpty(faultyOrdersList)) {
                log.debug("从供应商处查询，得到的异常的订单数量：{}", faultyOrdersList.size());
                orderService.insertBatchFaultyOrders(faultyOrdersList);
            }

        }

        /*List<Orders> submitFaiedOrdersList = orderService.listByStatus(Orders.Status.SUBMIT_FAIL);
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
        }*/

    }
}
