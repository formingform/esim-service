package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

/**
 * JsonPropertyOrder是gson的注解
 * JSONField 是 fastjson的注解（因为测试时fastjson来反序列化）
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"customer_order_line_ref", "product_code", "product_uom_qty", "card_uid"})
public class OrderLine {
    @JSONField(ordinal = 1)
    private String customer_order_line_ref;
    @JSONField(ordinal = 2)
    private String product_code;
    @JSONField(ordinal = 3)
    private Integer product_uom_qty;
    @JSONField(ordinal = 4)
    private String card_uid;
}