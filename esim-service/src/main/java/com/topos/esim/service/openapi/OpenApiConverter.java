package com.topos.esim.service.openapi;

import com.topos.esim.dao.entity.FaultyOrders;
import com.topos.esim.dao.entity.OrderPlan;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Pair;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Slf4j
public class OpenApiConverter {



    /**
     *
     * @param saleOrderList
     * @param ordersMap
     * @return 3个返回值。左：有最终状态的订单礼包；中：异常状态订单 （指查询/推送的状态，与订单当前的状态不匹配）；右：二维码记录
     */
    public static ImmutableTriple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>> convertSaleOrder(List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList, Map<String,Orders> ordersMap){
        List<Orders> confirmedOrderList = new ArrayList<Orders>();
        List<OrderQrcode> orderQrcodeList = new ArrayList<OrderQrcode>();
        List<FaultyOrders> faultyOrderList = new ArrayList<>();


        for(com.topos.esim.service.openapi.response.SaleOrder saleOrder : saleOrderList){
            BigDecimal supply_amountTotal = saleOrder.getAmount_total();

            if(saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
                if (saleOrder.getOrder_lines().get(0) != null){
                    //delivered-已发货(有实物卡) no_active-待激活(无实物卡,已经发货等待用户激活), 表示套餐已进入可激活状态; actived-已激活;
                    //
                    String orderRef = saleOrder.getCustomer_order_ref();
                    Orders orders = ordersMap.get(orderRef);
                    if(orders==null) {
                        log.error("供应商推送的订单，本地没有找到, orderRef={}", orderRef);
                        continue;
                    }

                    if(supply_amountTotal != null && supply_amountTotal.compareTo(BigDecimal.ZERO) > 0 && orders.getSupplyAmount().compareTo(supply_amountTotal) != 0) {
                        log.warn("supply price may be changed, productCode:{}, supplyAmount:{}, supplyAmount synced:{}", orders.getProductCode(), orders.getSupplyAmount(), supply_amountTotal);
                        orders.setSupplyAmount(supply_amountTotal);
                    }

                    if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) || "no_active".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) {
                        //原记录状态是提交成功/提交失败才会更新
                        if(orders.getStatus() == Orders.Status.SUBMIT_SUCCESS || orders.getStatus() == Orders.Status.SUBMIT_FAIL){
                            orders.setStatus(Orders.Status.RECHARGE_SUCCESS);
                            //order更新前的dataVersion
                            //orders.setDataVersion(orders.getDataVersion());
                            confirmedOrderList.add(orders);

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
                            //orders.setDataVersion(orders.getDataVersion());
                            confirmedOrderList.add(orders);
                        }else{
                            FaultyOrders faultyOrders = new FaultyOrders();
                            faultyOrders.setOrderId(orders.getId());
                            faultyOrders.setCurrentStatus(orders.getStatus().name());
                            faultyOrders.setNextStatus(Orders.Status.RECHARGE_FAIL.name());
                            faultyOrders.setDescription("supplier pushed order status:" + saleOrder.getOrder_lines().get(0).getStatus());
                            faultyOrderList.add(faultyOrders);
                        }

                    }
                }
            }
        }



        return new ImmutableTriple<List<Orders>, List<FaultyOrders>, List<OrderQrcode>>(confirmedOrderList, faultyOrderList, orderQrcodeList);
    }

    private static OrderQrcode getOrderQrcode(long orderId, Map<String, String> data) {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setOrderId(orderId);
        qrcode.setQrcodeContent(data.get("qrCodeContent"));
        qrcode.setValidTime(data.get("validTime"));
        return qrcode;
    }
}
