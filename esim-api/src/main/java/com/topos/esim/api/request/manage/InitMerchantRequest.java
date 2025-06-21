package com.topos.esim.api.request.manage;

import com.topos.esim.dao.entity.MerchantPrepayAccount;
import com.topos.esim.dao.entity.MerchantProduct;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.constraints.NotBlank;

@Data
public class InitMerchantRequest {

    @Schema(description = "商户编号" )
    @NotBlank(message = "merchant Id cannot be blank")
    private String merchantId;

    @Schema(description = "商户名称" )
    @NotBlank(message = "merchant name cannot be blank")
    private String merchantName;

    private Boolean enable = true;

    @Schema(description = "商户联系email地址" )
    private String email;

    @Schema(description = "商户联系电话" )
    private String phone;

    @Schema(description = "商户说明" )
    private String description;
}
