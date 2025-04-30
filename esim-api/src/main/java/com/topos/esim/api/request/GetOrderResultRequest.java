package com.topos.esim.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class GetOrderResultRequest {

    @NotNull(message = "order id cannot be null")
    @Schema(description = "订单ID", example = "1")
    private Long order_id;

    public String getPlainText(){
        return String.valueOf(order_id);
    }
}
