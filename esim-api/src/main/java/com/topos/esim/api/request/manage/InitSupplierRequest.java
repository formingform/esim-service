package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class InitSupplierRequest {

    @Schema(description = "供应商名称" )
    @NotBlank(message = "supplier name cannot be blank")
    private String supplierName;

    @Schema(description = "访问供应商URL" )
    @NotBlank(message = "access URL cannot be blank")
    private String accessUrl;

    @Schema(description = "访问供应商 access id" )
    @NotBlank(message = "access id cannot be blank")
    private String accessId;

    @Schema(description = "访问供应商 access key" )
    @NotBlank(message = "access key cannot be blank")
    private String accessKey;

    @Schema(description = "供应商支持得产品类型，多个之间用,分开" )
    private String productType = "esim";

    @Schema(description = "供应商回调esim的 access id，如果为空，则自动生成一对UUID，作为回调的accessId/accessKey" )
    private String callbackAccessId;

    @Schema(description = "供应商回调esim的 access key" )
    private String callbackAccessKey;

}
