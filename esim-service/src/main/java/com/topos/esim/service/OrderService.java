package com.topos.esim.service;


import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.OrderPlanMapper;
import com.topos.esim.dao.mapper.OrdersMapper;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.GetDataPlanStatusRequest;
import com.topos.esim.service.openapi.response.DataPlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class OrderService {

    @Resource
    private OrdersMapper ordersMapper;


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    @Resource
    private OrderPlanMapper orderPlanMapper;


    @Resource
    private OpenApiService openApiService;

    public Orders findOrder(long orderId) {
        return ordersMapper.selectByPrimaryKey(orderId);
    }


    @Transactional
    public Orders createOrder(MerchantProduct merchantProduct, String fromAddress, String merchantOrderRef, PayCurrency currency, String callBackUrl) {
        Orders orders = new Orders();
        orders.setProductId(merchantProduct.getProductId());
        orders.setProductType(merchantProduct.getProductType());
        orders.setMerchantId(merchantProduct.getMerchantId());
        orders.setFromAccount(fromAddress);
        orders.setMerchantOrderRef(merchantOrderRef);
        orders.setCurrency(currency);
        orders.setRetailPrice(merchantProduct.getRetailPrice());
        orders.setQty(1);
        orders.setRetailAmount(orders.getRetailPrice().multiply(new BigDecimal(orders.getQty())));
        orders.setSupplyPrice(merchantProduct.getEsimProduct().getSupplyPrice());
        orders.setSupplyAmount(orders.getSupplyPrice().multiply(new BigDecimal(orders.getQty())));
        orders.setStatus(Orders.Status.INIT);
        orders.setCallbackUrl(callBackUrl);

        ordersMapper.insert(orders);

        //得到记录ID。
        long orderId = orders.getId();

        return orders;
    }


    public OrderQrcode findOrderQrcode(Long orderId) {
        return orderQrcodeMapper.findOrderQrcodeByOrderId(orderId);
    }

    @Transactional
    public OrderPlan findOrderPlan(Long orderId) {

        log.debug("findOrderPlan, orderId:{}", orderId);
        OrderPlan orderPlan = orderPlanMapper.findOrderPlan(orderId);
        if(orderPlan!=null && orderPlan.getPlanState().equalsIgnoreCase("stoped")){
            //套餐已经结束
            return orderPlan;
        }
        GetDataPlanStatusRequest request = new GetDataPlanStatusRequest();
        request.setCustomer_order_ref(String.valueOf(orderId));
        request.setCustomer_order_line_ref(String.valueOf(orderId));
        DataPlanStatus dataPlanStatus = null;
        try {
            //本地没有套餐信息或者套餐尚未结束，需要从供应商处刷新
            dataPlanStatus = openApiService.getDataPlanStatus(request);
        }catch (Exception e){
            log.error("getDataPlanStatus for supplier error", e);
        }
        if(dataPlanStatus==null){
            //暂时返回本地套餐信息
            return orderPlan;
        }else{
            if(orderPlan==null){
                orderPlan = new OrderPlan();
                orderPlan.setOrderId(orderId);
            }
            orderPlan.setPlanId(dataPlanStatus.getPlan_id());
            orderPlan.setBuyDate(dataPlanStatus.getBuy_date());
            orderPlan.setActiveTime(dataPlanStatus.getActive_time());
            orderPlan.setExpiryTime(dataPlanStatus.getExpiry_time());
            orderPlan.setDataSize(dataPlanStatus.getData_size());
            orderPlan.setUsedSize(dataPlanStatus.getUsed_size());
            orderPlan.setLeftoverSize(dataPlanStatus.getLeftover_size());
            orderPlan.setPlanState(dataPlanStatus.getPlan_state());

            if(orderPlan.getOrderId()==null){
                //新增套餐数据
                orderPlanMapper.insert(orderPlan);
            }else{
                //刷新套餐数据
                orderPlanMapper.updateByPrimaryKey(orderPlan);
            }
            return orderPlan;
        }
    }


    @Transactional
    public void update(Orders orders) {
        ordersMapper.updateByPrimaryKey(orders);
    }


    public List<Orders> listByStatus(Orders.Status... status) {
        return ordersMapper.listByStatus(status);
    }



    @Transactional
    public void batchUpdate4submitSuccess(List<Orders> submitSuccessList) {
        if(!submitSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4submitSuccess(submitSuccessList);
        }
    }

    @Transactional
    public void batchUpdate4submitFailed(List<Orders> submitFailedList) {
        if(!submitFailedList.isEmpty()) {
            ordersMapper.batchUpdate4submitFailed(submitFailedList);
        }
    }

    @Transactional
    public void batchUpdate4rechargeResult(List<Orders> updateOrderList, List<OrderQrcode> orderQrcodeList) {
        if(!updateOrderList.isEmpty()) {
            ordersMapper.batchUpdate4rechargeResult(updateOrderList);
        }
        this.saveOrderQrCode(orderQrcodeList);
    }



    @Transactional
    public void batchUpdate4callCompleteSuccess(List<Orders> callCompleteSuccessList) {
        if(!callCompleteSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
    }

    @Transactional
    public void batchUpdate4callCancelSuccess(List<Orders> callCancelSuccessList) {
        if(!callCancelSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4callCancelSuccess(callCancelSuccessList);
        }
    }


    public void saveOrderQrCode(List<OrderQrcode> orderQrcodeList) {
        if(!orderQrcodeList.isEmpty()){
            orderQrcodeMapper.saveOrderQrCode(orderQrcodeList);
        }
    }

    public Orders findByCreateTxHash(String createTxHash) {
        return ordersMapper.findByCreateTxHash(createTxHash);
    }

    public Orders findBySettleTxHash(String settleTxHash) {
        return ordersMapper.findBySettleTxHash(settleTxHash);
    }

    public Orders findByRefundTxHash(String refundTxHash) {
        return ordersMapper.findByRefundTxHash(refundTxHash);
    }
}
