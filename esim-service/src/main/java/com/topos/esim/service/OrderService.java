package com.topos.esim.service;


import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.dao.entity.OriginVariant;
import com.topos.esim.dao.mapper.OrdersMapper;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    @Resource
    private OrdersMapper ordersMapper;


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    public Orders findOrder(long orderId) {
        return ordersMapper.selectByPrimaryKey(orderId);
    }


    public List<Orders> listOrder(List<Long> orderIdList) {
        return ordersMapper.listOrder(orderIdList);
    }


    | merchantOrderRef          | string | 必须   | 商户的订单编号，每个商户的每个订单必须唯一                                                                                                                          |
            | payCurrency          | string | 必须   | 支付币种(大小写敏感），目前支持：USDC                                                                                                                          |
            | payType              | string | 必须   | 支付方式(大小写敏感），目前支持：PREPAY（预付费）/ EIP3009（钱包模式）                                                                                                    |
            | productCode          | string | 必须   | 商品编码                                                                                                                                           |
            | receiveAuthorization | string | 可选   | 当payType=EIP3009，必须。是由app端生成的，用于充值合约调用token合约（支持EIP3009协议）的transferWithAuthorization(...)方法时的input data， 是0x开头的hex字符串<br/>当payType=Prepay时，为空。 |
            | callBackUrl          |string| 可选| 订单状态的回调地址                                                                                                                                      |


    /**
     *
     * @param merchantId
     * @param nonce
     * @param countryIso
     * @param fromAddress
     * @param originVariant, 包含动态字段"qty"
     * @param currency
     * @return
     */
    @Transactional
    public Orders createOrder(String merchantId, String fromAddress, String merchantOrderRef, String productCode, String currency) {
        Orders orders = new Orders();
        orders.setMerchantId(merchantId);
        orders.setFromAccount(fromAddress);
        orders.setMerchantOrderRef(merchantOrderRef);
        orders.setCurrency(currency);
        //todo: findEsimProductByProductCode(productCode)
        EsimProduct esimProduct = new EsimProduct();

        orders.setProductId();
        orders.setProductType("ESIM");
        orders.setQty(1);
        orders.setCurrency(originVariant.getCurrency());
        orders.setSupplyPrice(originVariant.getSupplyPrice());
        orders.setAmount(orders.getSupplyPrice().multiply(new BigDecimal(orders.getQty())));

        orders.setStatus(Orders.Status.INIT);
        orders.setNotifyStatus(0);

        ordersMapper.insert(orders);

        //得到记录ID。
        long esimOrderId = orders.getId();

        return orders;


    }

    @Transactional
    public void update(Orders orders) {
        ordersMapper.updateByPrimaryKey(orders);
    }

    @Transactional
    public List<Orders> listByStatus(Orders.Status status) {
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

    public List<Orders> list4callbackContract() {
        return  ordersMapper.list4callbackContract();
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

    public void updateStatus(long id, Orders.Status status) {
        ordersMapper.updateStatus(id, status);
    }

    public void saveOrderQrCode(List<OrderQrcode> orderQrcodeList) {
        if(!orderQrcodeList.isEmpty()){
            orderQrcodeMapper.saveOrderQrCode(orderQrcodeList);
        }

    }
}
