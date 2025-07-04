package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class InitSupplierResponse {
    @Schema(description = "供应商名称" )
    @NotBlank(message = "supplier name cannot be blank")
    private String supplierName;

    @Schema(description = "供应商回调 access id" )
    @NotBlank(message = "callback access id cannot be blank")
    private String callbackAccessId;

    @Schema(description = "供应商回调 access key" )
    @NotBlank(message = "callback access key cannot be blank")
    private String callbackAccessKey;
}
