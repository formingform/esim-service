package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetDataPlanStatusRequest {
    @JSONField(ordinal = 1)
    private String customer_order_ref;

    @JSONField(ordinal = 2)
    private String  customer_order_line_ref;
}
