package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"customer_order_ref"})
public class GetSaleOrderStatusRequest {
    @JSONField(ordinal = 1)
    private List<String> customer_order_ref;
}
