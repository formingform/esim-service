package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 售卖产品变体属性
 * @TableName variant_attribute
 */
@Data
public class OriginVariantAttribute {
    /**
     * 产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    @Schema(title = "产品变体编号", description = "", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String variantCode;

    /**
     * 属性编号，example: billing_period
     */
    @Schema(title = "属性编号", description = "", example = "billing_period")
    private String code;

    /**
     * 属性名称，example: 计费周期
     */
    @Schema(title = "属性名称", description = "", example = "计费周期")
    private String name;

    /**
     * 属性值，example: 30
     */
    @Schema(title = "属性值", description = "单个值", example = "30")
    private String value;
}