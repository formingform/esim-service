package com.topos.esim.service;


import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.exception.OrderNotFound;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.GetDataPlanStatusRequest;
import com.topos.esim.service.openapi.response.DataPlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
    private FaultyOrdersMapper faultyOrdersMapper;


    @Resource
    private OpenApiService openApiService;

    @Resource
    private EsimProductMapper esimProductMapper;

    @Resource
    private SystemConfig systemConfig;

    public Orders findOrder(long orderId) {
        return ordersMapper.selectByPrimaryKey(orderId);
    }

    public Orders checkOrder(long orderId) {
        Orders orders = ordersMapper.selectByPrimaryKey(orderId);
        if(orders == null){
            log.error("order not found, orderId:{}", orderId);
            throw new OrderNotFound();
        }
        return orders;
    }


    @Transactional
    public Orders createOrder(MerchantProduct merchantProduct, String fromAddress, String merchantOrderRef, PayCurrency currency, String callBackUrl) {
        Orders orders = new Orders();
        orders.setOrderRef(UUID.randomUUID().toString());
        orders.setProductCode(merchantProduct.getProductCode());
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
    public OrderPlan findOrderPlan(Orders order) {
        log.debug("findOrderPlan, orderId:{}", order.getId());
        OrderPlan orderPlan = orderPlanMapper.findOrderPlan(order.getId());
        if(systemConfig.isMockPlanData()){
            if(orderPlan == null){
                return mockOrderPlan(order);
            }else{
                return orderPlan;
            }
        }

        if(orderPlan!=null && orderPlan.getPlanState().equalsIgnoreCase("stoped")){
            //套餐已经结束
            return orderPlan;
        }
        GetDataPlanStatusRequest request = new GetDataPlanStatusRequest();
        request.setCustomer_order_ref(String.valueOf(order.getId()));
        request.setCustomer_order_line_ref(String.valueOf(order.getId()));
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
                orderPlan.setOrderId(order.getId());
            }
            orderPlan.setPlanId(dataPlanStatus.getPlan_id());
            orderPlan.setBuyDate(dataPlanStatus.getBuy_date());
            orderPlan.setActiveTime(dataPlanStatus.getActive_time());
            orderPlan.setExpiryTime(dataPlanStatus.getExpiry_time());
            orderPlan.setDataSize(dataPlanStatus.getData_size());
            orderPlan.setUsedSize(dataPlanStatus.getUsed_size());
            orderPlan.setLeftoverSize(dataPlanStatus.getLeftover_size());
            orderPlan.setPlanState(dataPlanStatus.getPlan_state());

            if(orderPlan.getId()==null){
                //新增套餐数据
                orderPlanMapper.insert(orderPlan);
            }else{
                //刷新套餐数据
                orderPlanMapper.updateByPrimaryKey(orderPlan);
            }
            return orderPlan;
        }
    }

    final private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private OrderPlan mockOrderPlan(Orders order) {
        //Orders order = ordersMapper.selectByPrimaryKey(orderId);
        EsimProduct esimProduct = esimProductMapper.findEsimProductByProductCode(order.getProductCode());

        OrderPlan orderPlan = new OrderPlan();
        orderPlan.setOrderId(order.getId());
        orderPlan.setBuyDate(order.getCreateTime().format(formatter));
        orderPlan.setDataSize(esimProduct.getDataSize());
        orderPlan.setUsedSize("0");
        orderPlan.setLeftoverSize(esimProduct.getDataSize());
        orderPlan.setActiveTime(order.getUpdateTime().format(formatter));
        orderPlan.setPlanState("actived");
        return orderPlan;
    }

    @Transactional
    public int update(Orders orders) {
        return ordersMapper.updateByPrimaryKey(orders);
    }


    public List<Orders> listByStatus(Orders.Status... status) {
        return ordersMapper.listByStatus(status);
    }

    /**
     * 提交订单到供应商成功后，更新本地订单记录
     * data_version + 1
     * @param submitSuccessList
     */
    @Transactional
    public void batchUpdate4submitSuccess(List<Orders> submitSuccessList) {
        if(!submitSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4submitSuccess(submitSuccessList);
        }
    }

    /**
     * 提交订单到供应商失败后，更新本地订单记录
     *  data_version + 1
     * @param submitFailedList
     */
    @Transactional
    public void batchUpdate4submitFailed(List<Orders> submitFailedList) {
        if(!submitFailedList.isEmpty()) {
            ordersMapper.batchUpdate4submitFailed(submitFailedList);
        }
    }

    /**
     * 供应商推送订单状态后，有明确订单状态后，更新本地订单记录的状态.
     * 更新：
     * 订单状态
     * data_version + 1
     *
     * @param updateOrderList
     * @param orderQrcodeList
     */
    @Transactional
    public void batchUpdate4rechargeCallbackResult(List<Orders> updateOrderList, List<OrderQrcode> orderQrcodeList, List<FaultyOrders> faultyOrdersList) {
        if(!updateOrderList.isEmpty()) {
            ordersMapper.batchUpdate4rechargeCallbackResult(updateOrderList);
        }
        this.saveOrderQrCode(orderQrcodeList);

        this.insertBatchFaultyOrders(faultyOrdersList);
    }


    @Transactional
    public void insertBatchFaultyOrders(List<FaultyOrders> faultyOrdersList){
        if(CollectionUtils.isNotEmpty(faultyOrdersList)){
            faultyOrdersMapper.insertBatchFaultyOrders(faultyOrdersList);
        }
    }


    /**
     * 本地主动轮询供应商订单，有明确订单状态后，更新本地订单记录的状态.
     * 更新：
     * 订单状态
     * query_supplier_times + 1
     * data_version + 1
     * @param updateOrderList
     * @param orderQrcodeList
     */
    @Transactional
    public void batchUpdate4rechargeQuerySupplierResult(List<Orders> updateOrderList, List<OrderQrcode> orderQrcodeList) {
        if(!updateOrderList.isEmpty()) {
            ordersMapper.batchUpdate4rechargeQuerySupplierResult(updateOrderList);
        }
        this.saveOrderQrCode(orderQrcodeList);
    }


    /**
     * 成功发送调用合约结算方法的交易
     * ata_version + 1
     * @param callCompleteSuccessList
     */
    @Transactional
    public void batchUpdate4callCompleteSuccess(List<Orders> callCompleteSuccessList) {
        if(!callCompleteSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
    }

    /**
     * 成功发送调用合约退款方法的交易
     * ata_version + 1
     * @param callCancelSuccessList
     */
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

    public Orders checkByCreateTxHash(String createTxHash) {
        Orders orders = ordersMapper.findByCreateTxHash(createTxHash);
        if(orders == null){
            log.error("order not found, createTxHash:{}", createTxHash);
            throw new OrderNotFound();
        }
        return orders;
    }

    public Orders checkBySettleTxHash(String settleTxHash) {
        Orders orders = ordersMapper.findBySettleTxHash(settleTxHash);
        if(orders == null){
            log.error("order not found, settleTxHash:{}", settleTxHash);
            throw new OrderNotFound();
        }
        return orders;
    }

    public Orders checkByRefundTxHash(String refundTxHash) {
        Orders orders = ordersMapper.findByRefundTxHash(refundTxHash);
        if(orders == null){
            log.error("order not found, refundTxHash:{}", refundTxHash);
            throw new OrderNotFound();
        }
        return orders;
    }

    public List<Orders> listByIds(List<Long> orderIdList) {
        if(CollectionUtils.isNotEmpty(orderIdList)){
            return ordersMapper.listByIds(orderIdList);
        }
        return new ArrayList<Orders>();
    }



    public List<Orders> listByRefs(List<String> orderRefList) {
        if(CollectionUtils.isNotEmpty(orderRefList)){
            return ordersMapper.listByRefs(orderRefList);
        }
        return new ArrayList<Orders>();
    }

    /**
     * 本地主动轮询供应商订单，无明确订单状态后，更新本地订单记录.
     * 更新：
     * query_supplier_times + 1
     * data_version + 1
     * @param ordersList
     */
    public void updateQuerySupplierTimes(List<Orders> ordersList) {
        if(CollectionUtils.isNotEmpty(ordersList)){
            ordersMapper.updateQuerySupplierTimes(ordersList);
        }
    }

    public Orders findByMerchantIdAndMerchantOrderRef(String merchantId, String merchantOrderRef) {
        return ordersMapper.findByMerchantIdAndMerchantOrderRef(merchantId, merchantOrderRef);
    }
}
