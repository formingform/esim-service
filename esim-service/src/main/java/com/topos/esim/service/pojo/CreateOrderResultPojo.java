package com.topos.esim.service.pojo;

import com.topos.esim.common.enums.PayCurrency;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateOrderResultPojo {
    @Schema(description = "商户的订单编号，每个商户的每个订单必须唯一 ", example = "mer_order_001")
    private String merchantOrderRef;

    @Schema(description = "商品单价", example = "12.99")
    private BigDecimal retailPrice;

    @Schema(description = "用户支付币种", example = "USDC")
    private PayCurrency retailCurrency;
}
