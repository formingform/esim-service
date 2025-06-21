package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class PutOnMerchantProductRequest {
    @Schema(description = "商户编号" )
    @NotBlank(message = "merchant Id cannot be blank")
    private String merchantId;

    @Schema(description = "商品编号" )
    @NotBlank(message = "product code cannot be blank")
    private String productCode;

    @Schema(description = "商品编号" )
    @NotNull(message = "product retail price be blank")
    @DecimalMin(value = "0.0", message = "retail price should > 0.0")
    private BigDecimal retailPrice;

    @Schema(description = "是否下架，如果要下架，则设置为：true")
    private boolean offShelve;

}
