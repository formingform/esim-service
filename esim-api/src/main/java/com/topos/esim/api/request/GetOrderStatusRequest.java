package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class GetOrderStatusRequest {
    @Schema(description = "商户订单编号列表，每个商户的每个订单必须唯一 ")
    @NotEmpty(message = "merchantOrderRef list cannot be empty")
    private List<String> merchantOrderRef;


}
