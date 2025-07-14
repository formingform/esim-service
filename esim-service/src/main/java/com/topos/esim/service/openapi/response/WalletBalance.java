package com.topos.esim.service.openapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletBalance {
    @Schema(description = "余额" )
    private BigDecimal wallet_balance;

    @Schema(description = "币种" )
    private String currency;
}
