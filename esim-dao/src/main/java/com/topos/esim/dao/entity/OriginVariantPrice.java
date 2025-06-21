package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OriginVariantPrice {
    @Schema(title = "产品编码(实际山是变体编码）", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String productCode;
    @Schema(title = "价格", example = "9.9")
    private BigDecimal price;
    @Schema(title = "货币代码", example = "USD")
    private String currency;
}
