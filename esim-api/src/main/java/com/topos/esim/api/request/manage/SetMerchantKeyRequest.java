package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SetMerchantKeyRequest {
    @Schema(description = "商户编号" )
    @NotBlank(message = "merchant Id cannot be blank")
    private String merchantId;

    @Schema(description = "商户RSA公钥" )
    @NotBlank(message = "merchant RSA public key cannot be blank")
    private String merchantPublicKey;


    @Schema(description = "esim服务对应此商户的RSA私钥，需要DES加密后base64编码存储" )
    @NotBlank(message = "esim RSA private key cannot be blank")
    private String esimPrivateKey;

}
