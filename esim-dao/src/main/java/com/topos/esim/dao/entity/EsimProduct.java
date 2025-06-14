package com.topos.esim.dao.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 商品表，如以后需临售其他类型商品，则另外建立相应表
 * @TableName esim_product
 */
@Data
public class EsimProduct extends BaseDomain {
    /**
     * ID
     */
    private Long id;

    /**
     * 自己生成的UUID
     */
    private String productCode;

    /**
     * 供应商ID,supplier.id
     */
    private Integer supplierId;


    /**
     * 原始product_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    private String originProductCode;

    /**
     * 原始variant_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    private String originVariantCode;

    /**
     * 商品名称：区域（国家名称）+ dataSize + days + PlanType，从origin_product/origin_variant中解析出来
     */
    private String productName;

    /**
     * 供应商价格, example: 9.9
     */
    private BigDecimal supplyPrice;

    /**
     * 商品结算币种，example：USD
     */
    private String currency;

    /**
     * 天数, 从origin_variant_attribute中, example: 10
     */
    private Integer days;

    /**
     * 套餐类型,从origin_product_parameter来: Total, Daily
     */
    private String planType;

    /**
     * 数据流量,从origin_product_parameter来, example：10240，单位：MB
     */
    private String dataSize;

    /**
     * MCC,从origin_product_parameter来
     */
    private String mcc;

    /**
     * 流量用完后，网络的限速,从origin_product.website_description中解析而来，example:128kbps
     */
    private String throttledSpeed;

    /**
     * 产品下架, 从origin_product来。为true时表示不再售卖此产品
     */
    private Integer offShelve;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;


    private List<ProductCountry> productCountryList;
}