package com.topos.esim.api.utils;

import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OpenApiConverter {

    public static Pair<List<Orders>, List<OrderQrcode>> convertSaleOrder(List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList){
        List<Orders> updateOrderList = new ArrayList<Orders>();
        List<OrderQrcode> orderQrcodeList = new ArrayList<OrderQrcode>();
        for(com.topos.esim.service.openapi.response.SaleOrder saleOrder : saleOrderList){
            if(saleOrder!=null && saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
                if (saleOrder.getOrder_lines().get(0) != null){
                    //delivered-已发货(有实物卡) no_active-待激活(无实物卡,已经发货等待用户激活), 表示套餐已进入可激活状态; actived-已激活;
                    //
                    if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) || "no_active".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) {
                        Orders orders = new Orders();
                        orders.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        orders.setStatus(Orders.Status.RECHARGE_SUCCESS);
                        updateOrderList.add(orders);

                        if(saleOrder.getOrder_lines().get(0).getData()!=null && !saleOrder.getOrder_lines().get(0).getData().isEmpty()) {
                            orderQrcodeList.add(getOrderQrcode(orders.getId(), saleOrder.getOrder_lines().get(0).getData().get(0)));
                        }
                    } else if ("actived".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //已经激活
                        //只需更新order_qrcode


                    } else if ("cancel".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //充值失败
                        Orders orders = new Orders();
                        orders.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        orders.setStatus(Orders.Status.RECHARGE_FAIL);
                        updateOrderList.add(orders);
                    }
                }
            }
        }
        return new ImmutablePair<List<Orders>, List<OrderQrcode>>(updateOrderList, orderQrcodeList);
    }

    private static OrderQrcode getOrderQrcode(long orderId, Map<String, String> data) {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setOrderId(orderId);
        qrcode.setUid(data.get("uid"));
        qrcode.setApn(data.get("apn"));
        qrcode.setPuk(data.get("puk"));
        qrcode.setPin(data.get("pin"));
        qrcode.setPlanId(data.get("plan_id"));
        qrcode.setQrcodeContent(data.get("qrCodeContent"));
        qrcode.setValidTime(data.get("validTime"));
        qrcode.setStatus(data.get("state"));

        return qrcode;
    }
}
