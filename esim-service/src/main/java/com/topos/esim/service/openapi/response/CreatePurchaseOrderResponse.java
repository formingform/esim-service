package com.topos.esim.service.openapi.response;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePurchaseOrderResponse{
    @JSONField(ordinal = 1)
    private String customer_order_ref;
    @JSONField(ordinal = 2)
    private BigDecimal amount_untaxed;
    @JSONField(ordinal = 3)
    private BigDecimal amount_tax;
    @JSONField(ordinal = 4)
    private BigDecimal amount_total;
    @JSONField(ordinal = 5)
    private String currency;
    @JSONField(ordinal = 6)
    private BigDecimal wallet_balance;
}