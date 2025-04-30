package com.topos.esim.service.openapi.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

import java.util.List;


/**
 *
 * JSONField 是 fastjson2的注解（在做摘要时，是用fastjson2来序列化请求对象的）
 * </p>
 *
 * JsonPropertyOrder JsonInclude 是jackson的注解
 * 因为用restTemplate发送请求时，缺省时用jackson来序列化请求对象的。
 * 因此两个都要，并且，都要对null值忽略，并保持字段顺序一致。
 * 当然，也可以在restTemplate发送请求时，用fastjson2来代替缺省的jackson, 那就需要在com.topos.esim.service.config.RestTemplateConfiguration()对restTemplate做出配置。
 * 总之，摘要时和发送时，要保证处理的字段值和顺序一致
 */

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"customer_order_ref", "payment_method", "order_lines"})
public class CreateEsimOrderRequest {
    @JSONField(ordinal = 1)
    private String customer_order_ref;
    @JSONField(ordinal = 2)
    private String payment_method;
    @JSONField(ordinal = 3)
    private List<OrderLine> order_lines;
}
