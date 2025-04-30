package com.topos.esim.service.openapi.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetProductPriceResponse {
    private String variant_code;

    private BigDecimal price;

    private String currency;
}
