package com.topos.esim.dao.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class EsimOrderLine {
    @Schema(description="ID")
    private Long id;
    @Schema(description="esim_order.id")
    private Long esimOrderId;
    @Schema(description="产品变体代码")
    private String variantCode;
    @Schema(description="供应商价格, example: 9.9")
    private BigDecimal supplyPrice;
    @Schema(description="币别, example: CNY。不是固定的, 看我方销售人员和你们的沟通, 会给你方定个支付币别, 返回的就是这个支付币别")
    private String currency;
    @Schema(description="购买数量")
    private Integer qty;
    @Schema(description="金额小计, example: 19.9")
    private BigDecimal amount;
}
