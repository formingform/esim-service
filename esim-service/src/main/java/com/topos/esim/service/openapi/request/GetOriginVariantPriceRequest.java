package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"product_code", "start", "length"})
public class GetOriginVariantPriceRequest {
    @JSONField(ordinal = 1)
    private List<String> product_code;
    @JSONField(ordinal = 2)
    private int start;
    @JSONField(ordinal = 3)
    private int length;
}
