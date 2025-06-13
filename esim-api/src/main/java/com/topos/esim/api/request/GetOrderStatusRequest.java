package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class GetOrderStatusRequest {
    @Schema(description = "商户的订单编号，每个商户的每个订单必须唯一 ", example = "mer_order_001")
    @NotEmpty(message = "merchantOrderRef cannot be empty")
    private String merchantOrderRef;
}
