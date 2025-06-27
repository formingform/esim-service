package com.topos.esim.service.openapi;

import com.topos.esim.dao.entity.FaultyOrders;
import com.topos.esim.dao.entity.OrderPlan;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class OpenApiConverter {

    //返回有明确状态的订单，以及成功的二维码
    public static ImmutableTriple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>> convertSaleOrder(List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList, Map<Long,Orders> ordersMap){
        List<Orders> updateOrderList = new ArrayList<Orders>();
        List<OrderQrcode> orderQrcodeList = new ArrayList<OrderQrcode>();
        List<FaultyOrders> faultyOrderList = new ArrayList<>();


        for(com.topos.esim.service.openapi.response.SaleOrder saleOrder : saleOrderList){
            if(saleOrder!=null && saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
                if (saleOrder.getOrder_lines().get(0) != null){
                    //delivered-已发货(有实物卡) no_active-待激活(无实物卡,已经发货等待用户激活), 表示套餐已进入可激活状态; actived-已激活;
                    //
                    Long orderId = Long.parseLong(saleOrder.getCustomer_order_ref());
                    Orders orders = ordersMap.get(orderId);
                    if(orders==null) {
                        log.error("供应商推送的订单，本地没有找到, orderId={}", orderId);
                        continue;
                    }

                    if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) || "no_active".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) {
                        //原记录状态是提交成功/提交失败才会更新
                        if(orders.getStatus() == Orders.Status.SUBMIT_SUCCESS || orders.getStatus() == Orders.Status.SUBMIT_FAIL){
                            orders.setStatus(Orders.Status.RECHARGE_SUCCESS);
                            //order更新前的dataVersion
                            orders.setDataVersion(orders.getDataVersion());
                            updateOrderList.add(orders);

                            if(saleOrder.getOrder_lines().get(0).getData()!=null && !saleOrder.getOrder_lines().get(0).getData().isEmpty()) {
                                orderQrcodeList.add(getOrderQrcode(orders.getId(), saleOrder.getOrder_lines().get(0).getData().get(0)));
                            }
                        }else{
                            FaultyOrders faultyOrders = new FaultyOrders();
                            faultyOrders.setOrderId(orders.getId());
                            faultyOrders.setCurrentStatus(orders.getStatus().name());
                            faultyOrders.setNextStatus(Orders.Status.RECHARGE_SUCCESS.name());
                            faultyOrders.setDescription("supplier pushed order status:" + saleOrder.getOrder_lines().get(0).getStatus());
                            faultyOrderList.add(faultyOrders);
                        }

                    } else if ("actived".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //已经激活
                        if(orders.getStatus() != Orders.Status.COMPLETED){
                            FaultyOrders faultyOrders = new FaultyOrders();
                            faultyOrders.setOrderId(orders.getId());
                            faultyOrders.setCurrentStatus(orders.getStatus().name());
                            faultyOrders.setNextStatus("actived");
                            faultyOrders.setDescription("supplier pushed order status: actived");
                            faultyOrderList.add(faultyOrders);
                        }


                    } else if ("cancel".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //充值失败
                        //原记录状态是提交成功/提交失败才会更新
                        if(orders.getStatus() == Orders.Status.SUBMIT_SUCCESS || orders.getStatus() == Orders.Status.SUBMIT_FAIL){
                            orders.setStatus(Orders.Status.RECHARGE_FAIL);
                            //order更新前的dataVersion
                            orders.setDataVersion(orders.getDataVersion());
                            updateOrderList.add(orders);
                        }else{
                            FaultyOrders faultyOrders = new FaultyOrders();
                            faultyOrders.setOrderId(orders.getId());
                            faultyOrders.setCurrentStatus(orders.getStatus().name());
                            faultyOrders.setNextStatus(Orders.Status.RECHARGE_SUCCESS.name());
                            faultyOrders.setDescription("supplier pushed order status:" + saleOrder.getOrder_lines().get(0).getStatus());
                            faultyOrderList.add(faultyOrders);
                        }

                    }
                }
            }
        }
        return new ImmutableTriple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>>(updateOrderList, faultyOrderList, orderQrcodeList);
    }

    private static OrderQrcode getOrderQrcode(long orderId, Map<String, String> data) {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setOrderId(orderId);
        qrcode.setQrcodeContent(data.get("qrCodeContent"));
        qrcode.setValidTime(data.get("validTime"));
        return qrcode;
    }
}
