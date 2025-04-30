package com.topos.esim.common.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class PurchaseVariant {

    @NotEmpty(message = "variantCode cannot be empty")
    @Schema(description = "产品变体编码", example = "93c398f7-735d-4b37-8c54-9278292c29a3, 93c398f7-735d-4b37-8c54-9278292c29a3")
    private String variant_code;

    @NotEmpty(message = "quantity cannot be empty")
    @Schema(title = "购买数量", description = "购买数量", example = "1")
    private int quantity;

    public String getPlainText(){
        return variant_code + quantity;
    }
}
