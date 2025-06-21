package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Data
public class MerchantPrepayAccountRequest {
    @Schema(description = "商户编号" )
    @NotBlank(message = "merchant Id cannot be blank")
    private String merchantId;

    @Schema(description = "tokenId. 1: USDT 2: USDC" )
    @Positive(message = "token id")
    private int tokenId;

    @Schema(description = "预付费账户的KMS key id" )
    @NotBlank(message = "KMS key id cannot be blank")
    private String kmsKeyId;

    @Schema(description = "预付费账户地址" )
    @NotBlank(message = "prepay account address cannot be blank")
    private String prepayAddress;
}
