package com.topos.esim.service;


import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.EsimProductMapper;
import com.topos.esim.dao.mapper.OrderPlanMapper;
import com.topos.esim.dao.mapper.OrdersMapper;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.abi.datatypes.Int;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    @Resource
    private OrdersMapper ordersMapper;


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    @Resource
    private OrderPlanMapper orderPlanMapper;


    @Resource
    private EsimProductMapper esimProductMapper;

    public Orders findOrder(long orderId) {
        return ordersMapper.selectByPrimaryKey(orderId);
    }


    @Transactional
    public Orders createOrder(MerchantProduct merchantProduct, String fromAddress, String merchantOrderRef, PayCurrency currency, String callBackUrl) {
        Orders orders = new Orders();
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

    public OrderPlan findOrderPlan(Long orderId) {
        return orderPlanMapper.findOrderPlan(orderId);
    }

    @Transactional
    public void update(Orders orders) {
        ordersMapper.updateByPrimaryKey(orders);
    }


    public List<Orders> listByStatus(Orders.Status... status) {
        return ordersMapper.listByStatus(status);
    }



    @Transactional
    public void batchUpdate4submit(List<Orders> submitSuccessList) {
        if(!submitSuccessList.isEmpty()) {
            ordersMapper.batchUpdate4submit(submitSuccessList);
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
}
