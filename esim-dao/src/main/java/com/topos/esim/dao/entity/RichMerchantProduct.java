package com.topos.esim.dao.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RichMerchantProduct {
    /**
     * id
     */
    private Long id;

    /**
     * 商户ID
     */
    private String merchantId;

    /**
     * esim_product.product_code
     */
    private String productCode;

    /**
     * 商品类别, 目前固定：esim
     */
    private String productType;

    /**
     * 应用端零售价格, example: 9.9，必须>=supply_price
     */
    private BigDecimal retailPrice;

    /**
     * 产品下架,为true时表示商户不再支持售卖此产品
     */
    private Boolean offShelve;

    /**
     * 商品名称：区域（国家名称）+ dataSize + days + PlanType，从origin_product/origin_variant中解析出来
     */
    private String productName;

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
     * 流量用完后，网络的限速,从origin_product.website_description中解析而来，example:128kbps
     */
    private String throttledSpeed;

    private String originProductCode;

    private List<ProductCountry> productCountryList;
}
