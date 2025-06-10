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

        List<String> orderIdList = ordersList.stream().map(esimOrder -> String.valueOf(esimOrder.getId())).toList();
        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref(orderIdList);

        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

        Pair<List<Orders>, List<OrderQrcode>>  pair =  OpenApiConverter.convertSaleOrder(saleOrderList);
        List<Orders> updateOrderList = pair.getLeft();
        List<OrderQrcode> orderQrcodeList = pair.getRight();

/*        for(com.topos.esim.service.openapi.response.SaleOrder saleOrder : saleOrderList){
            if(saleOrder!=null && saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
                if (saleOrder.getOrder_lines().get(0) != null){
                    if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) ) { //成功
                        EsimOrder esimOrder = new EsimOrder();
                        esimOrder.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        esimOrder.setStatus(EsimOrder.Status.RECHARGE_SUCCESS);
                        updateOrderList.add(esimOrder);

                        if(saleOrder.getOrder_lines().get(0).getData()!=null && !saleOrder.getOrder_lines().get(0).getData().isEmpty()) {
                            orderQrcodeList.add(this.getOrderQrcode(esimOrder.getId(), saleOrder.getOrder_lines().get(0).getData().get(0)));
                        }

                    } else if ("cancel".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //充值失败
                        EsimOrder esimOrder = new EsimOrder();
                        esimOrder.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        esimOrder.setStatus(EsimOrder.Status.RECHARGE_FAIL);
                        updateOrderList.add(esimOrder);
                    }
                }
            }

        }*/

        if(!updateOrderList.isEmpty()){
            orderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
        }



        log.debug("开始查询订单成功, 订单esim尚未激活的记录，去查询是否用户是否激活，计算失效时间");
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.COMPLETED);
    }


    /*private OrderQrcode getOrderQrcode(long esimOrderId, Map<String, String> data) {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setEsimOrderId(esimOrderId);
        qrcode.setUid(data.get("uid"));
        qrcode.setApn(data.get("apn"));
        qrcode.setPuk(data.get("puk"));
        qrcode.setPin(data.get("pin"));
        qrcode.setPlanId(data.get("plan_id"));
        qrcode.setQrcodeContent(data.get("qrCodeContent"));
        qrcode.setValidTime(data.get("validTime"));
        qrcode.setStatus(data.get("state"));

        return qrcode;
    }*/
}
