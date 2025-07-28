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
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class QueryChannelTask {
    @Resource
    private OrderService orderService;

    @Resource
    private OpenApiService openApiService;

    @Resource
    private SystemConfig systemConfig;

    @Scheduled(initialDelayString = "${QueryChannelTask.initDelay}", fixedDelayString = "${QueryChannelTask.fixedDelay}")
    public void queryChannel() {
        log.debug("开始QueryChannelTask");
        List<Orders> queryOrdersList = orderService.listTopByStatus(systemConfig.getTaskBatchSize(), Orders.Status.SUBMIT_SUCCESS);
        log.debug("一共有：{}订单成功提交到供应商，需要从供应商处查询处理状态", queryOrdersList.size());
        if(queryOrdersList.isEmpty()) {
            return;
        }

        StopWatch stopWatch = new StopWatch("QueryChannelTaskWatch");


        Map<String, Orders> ordersMap =  queryOrdersList.stream().collect(Collectors.toMap(Orders::getOrderRef,each->each,(value1, value2) -> value1));

        List<String> orderRefList = queryOrdersList.stream().map(Orders::getOrderRef).toList();
        log.debug("需要查询的本地订单ref:{}", JSON.toJSONString(orderRefList));
        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref(orderRefList);

        //这里返回的订单数量，应该和我们查询的orderIdList数量一致
        stopWatch.start("watchTask getSaleOrderStatus");
        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);
        stopWatch.stop();

        //返回有响应的订单
        //List<Long> responseOrderIdList = saleOrderList.stream().map(order -> Long.parseLong(order.getCustomer_order_ref())).toList();
        Set<String> responseOrderRefSet= saleOrderList.stream().map(SaleOrder::getCustomer_order_ref).collect(Collectors.toSet());
        log.debug("从供应商处查询返回的订单ref:{}", JSON.toJSONString(responseOrderRefSet));


        Collection<String> orderRefNotExistInSupplier = CollectionUtils.subtract(orderRefList, responseOrderRefSet);
        log.debug("从供应商处没有查询到的订单ref：{}", orderRefNotExistInSupplier);

        //返回有最终结果的订单，以及成功的二维码
        stopWatch.start("watchTask convertSaleOrder");
        Triple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>> triple = OpenApiConverter.convertSaleOrder(saleOrderList, ordersMap);
        stopWatch.stop();

        log.debug(stopWatch.prettyPrint());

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
}
