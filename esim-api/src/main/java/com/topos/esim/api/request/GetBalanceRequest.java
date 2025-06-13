package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.topos.esim.common.enums.PayCurrency;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class GetBalanceRequest {

    @NotEmpty(message = "currency cannot be empty")
    @Schema(description = "币种", example = "USDC")
    private PayCurrency currency;


}
