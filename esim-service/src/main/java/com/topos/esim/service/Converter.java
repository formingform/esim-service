package com.topos.esim.service;

import com.topos.esim.common.CurrencyConverter;
import com.topos.esim.common.pojo.OrderResult;
import com.topos.esim.dao.entity.Orders;

import java.time.ZoneOffset;

public class Converter {
    public static OrderResult convert2OrderResult(Orders orders){

        OrderResult result = new OrderResult();
        result.setOrder_id(orders.getId());
        result.setCountry_iso(orders.getCountryIso());
        result.setBeneficial_account(orders.getBeneficialAccount());
        result.setAmount(orders.getAmount().toString());

        //展示给用户时，用USDT
        result.setCurrency(CurrencyConverter.convertToUSDT(orders.getCurrency()));
        result.setTx_hash(orders.getCreateTxHash());
        result.setCreate_time(orders.getCreateTime().atZone(ZoneOffset.UTC).toInstant().toEpochMilli());

        if (Orders.Status.COMPLETED == orders.getStatus()) {
            result.setStatus(OrderResult.Status.SUCCESS);
        } else if (Orders.Status.COMPLETE_FAIL == orders.getStatus()) {
            result.setStatus(OrderResult.Status.SUCCESS_AND_SETTLE_REQUIRED);
        } else if (Orders.Status.CANCELED == orders.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED);
        } else if (Orders.Status.CANCEL_FAIL == orders.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED_AND_REFUND_REQUIRED);
        } else if (Orders.Status.PREPAY_FAIL == orders.getStatus()) {
            result.setStatus(OrderResult.Status.FAILED_ON_PREPAY);
        } else {
            result.setStatus(OrderResult.Status.ON_PROCESSING);
        }
        return result;
    }

}
