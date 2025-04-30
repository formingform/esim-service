package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"customer_order_ref"})
public class GetSaleOrderEsimQrcodeRequest {
    @JSONField(ordinal = 1)
    // 多个用,分开，"5688201,5688202,5688203"
    private String customer_order_ref;
}
