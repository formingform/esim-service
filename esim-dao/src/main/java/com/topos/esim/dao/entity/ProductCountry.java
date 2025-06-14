package com.topos.esim.dao.entity;

import lombok.Data;

/**
 * 商品国家关系表
 * @TableName product_country
 */
@Data
public class ProductCountry extends BaseDomain {
    /**
     * ID
     */
    private Long id;
    /**
     * 原始product_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    private String originProductCode;

    /**
     * 商品类别, 目前固定：esim
     */
    private String productType;

    /**
     * 国家2位ISO代码，从origin_product_parameter来
     */
    private String countryCode;

    /**
     * 国家名称，根据country_code,从country.name来
     */
    private String countryName;

    /**
     * 运营商, 从origin_product.website_description中解析而来(配合country.alias)，example：ChinaMobile
     */
    private String provider;

    /**
     * 网络类型，从origin_product.website_description中解析而来(配合country.alias)，example: 3G/4G/5G
     */
    private String network;

    /**
     * 是否支持网络共享，从origin_product.website_description中解析Hotspot sharing:support而来(配合country.alias)，
     */
    private Boolean hotspotSharing;

    /**
     * APN，从origin_product.website_description中解析而来(配合country.alias)，example: cmhk
     */
    private String apn;
}