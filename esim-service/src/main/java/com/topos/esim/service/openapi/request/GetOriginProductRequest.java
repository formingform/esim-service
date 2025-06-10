package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"product_type", "start", "length"})
public class GetOriginProductRequest {
    @JSONField(ordinal = 1)
    private String product_type;
    @JSONField(ordinal = 2)
    private int start;
    @JSONField(ordinal = 3)
    private int length;
}
