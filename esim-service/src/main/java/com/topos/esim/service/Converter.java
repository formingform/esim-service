package com.topos.esim.service;

import com.topos.esim.common.CurrencyConverter;
import com.topos.esim.common.pojo.OrderResult;
import com.topos.esim.dao.entity.EsimOrder;

import java.time.ZoneOffset;

public class Converter {
    public static OrderResult convert2OrderResult(EsimOrder esimOrder){

        OrderResult result = new OrderResult();
        result.setOrder_id(esimOrder.getId());
        result.setCountry_iso(esimOrder.getCountryIso());
        result.setBeneficial_account(esimOrder.getBeneficialAccount());
        result.setAmount(esimOrder.getAmount().toString());

        //展示给用户时，用USDT
        result.setCurrency(CurrencyConverter.convertToUSDT(esimOrder.getCurrency()));
        result.setTx_hash(esimOrder.getCreateTxHash());
        result.setCreate_time(esimOrder.getCreateTime().atZone(ZoneOffset.UTC).toInstant().toEpochMilli());

        if (EsimOrder.Status.COMPLETED == esimOrder.getStatus()) {
            result.setStatus(OrderResult.Status.SUCCESS);
        } else if (EsimOrder.Status.COMPLETE_FAIL == esimOrder.getStatus()) {
            result.setStatus(OrderResult.Status.SUCCESS_AND_SETTLE_REQUIRED);
        } else if (EsimOrder.Status.CANCELED == esimOrder.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED);
        } else if (EsimOrder.Status.CANCEL_FAIL == esimOrder.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED_AND_REFUND_REQUIRED);
        } else if (EsimOrder.Status.PREPAY_FAIL == esimOrder.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED_ON_PREPAY);
        } else {
            result.setStatus(OrderResult.Status.ON_PROCESSING);
        }
        return result;
    }

}
