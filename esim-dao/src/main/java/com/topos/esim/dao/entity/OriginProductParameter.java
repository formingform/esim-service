package com.topos.esim.dao.entity;

import lombok.Data;

/**
 * 产品参数
 * @TableName product_parameter
 */
@Data
public class OriginProductParameter extends BaseDomain {
    /**
     * 产品编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    private String productCode;

    /**
     * 属性编号，example: billing_period
     */
    private String code;

    /**
     * 属性名称，example: 计费周期
     */
    private String name;

    /**
     * 属性值，example: 30
     */
    private String value;
}