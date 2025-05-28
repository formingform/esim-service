package com.topos.esim.service;


import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.dao.entity.Variant;
import com.topos.esim.dao.mapper.EsimOrderLineMapper;
import com.topos.esim.dao.mapper.EsimOrderMapper;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class EsimOrderService {

    @Resource
    private EsimOrderMapper esimOrderMapper;


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    @Resource
    private EsimOrderLineMapper esimOrderLineMapper;


    public EsimOrder findOrder(long orderId) {
        return esimOrderMapper.selectByPrimaryKey(orderId);
    }


    public List<EsimOrder> listOrder(List<Long> orderIdList) {
        return esimOrderMapper.listOrder(orderIdList);
    }

    /**
     *
     * @param apiKey
     * @param nonce
     * @param countryIso
     * @param fromAddress
     * @param variant, 包含动态字段"qty"
     * @param currency
     * @return
     */
    @Transactional
    public EsimOrder createOrder(String apiKey, String nonce, String countryIso, String fromAddress, String beneficialAccount, Variant variant,String currency) {
        EsimOrder esimOrder = new EsimOrder();
        esimOrder.setApiKey(apiKey);
        esimOrder.setNonce(nonce);
        esimOrder.setFromAccount(fromAddress);
        esimOrder.setBeneficialAccount(beneficialAccount);
        esimOrder.setCountryIso(countryIso);
        esimOrder.setCurrency(currency);

        esimOrder.setVariantCode(variant.getVariantCode());
        esimOrder.setQty((Integer)variant.getField("qty"));
        esimOrder.setCurrency(variant.getCurrency());
        esimOrder.setSupplyPrice(variant.getSupplyPrice());
        esimOrder.setAmount(esimOrder.getSupplyPrice().multiply(new BigDecimal(esimOrder.getQty())));

        esimOrder.setStatus(EsimOrder.Status.INIT);
        esimOrder.setNotifyStatus(0);

        esimOrderMapper.insert(esimOrder);

        //得到记录ID。
        long esimOrderId = esimOrder.getId();

        return esimOrder;


    }

    @Transactional
    public void update(EsimOrder esimOrder) {
        esimOrderMapper.updateByPrimaryKey(esimOrder);
    }

    @Transactional
    public List<EsimOrder> listByStatus(EsimOrder.Status status) {
        return esimOrderMapper.listByStatus(status);
    }

    @Transactional
    public void batchUpdate4submit(List<EsimOrder> submitSuccessList) {
        if(!submitSuccessList.isEmpty()) {
            esimOrderMapper.batchUpdate4submit(submitSuccessList);
        }
    }

    @Transactional
    public void batchUpdate4rechargeResult(List<EsimOrder> updateOrderList, List<OrderQrcode> orderQrcodeList) {
        if(!updateOrderList.isEmpty()) {
            esimOrderMapper.batchUpdate4rechargeResult(updateOrderList);
        }
        this.saveOrderQrCode(orderQrcodeList);
    }

    public List<EsimOrder> list4callbackContract() {
        return  esimOrderMapper.list4callbackContract();
    }

    @Transactional
    public void batchUpdate4callCompleteSuccess(List<EsimOrder> callCompleteSuccessList) {
        if(!callCompleteSuccessList.isEmpty()) {
            esimOrderMapper.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
    }

    @Transactional
    public void batchUpdate4callCancelSuccess(List<EsimOrder> callCancelSuccessList) {
        if(!callCancelSuccessList.isEmpty()) {
            esimOrderMapper.batchUpdate4callCancelSuccess(callCancelSuccessList);
        }
    }

    public void updateStatus(long id, EsimOrder.Status status) {
        esimOrderMapper.updateStatus(id, status);
    }

    public void saveOrderQrCode(List<OrderQrcode> orderQrcodeList) {
        if(!orderQrcodeList.isEmpty()){
            orderQrcodeMapper.saveOrderQrCode(orderQrcodeList);
        }

    }
}
