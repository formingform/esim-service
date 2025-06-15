package com.topos.esim.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
@Data
public class GetOrderPlanStatusRequest {
    @Schema(description = "商户订单编号，每个商户的每个订单必须唯一 ")
    @NotEmpty(message = "merchantOrderRef cannot be empty")
    private String merchantOrderRef;
}
