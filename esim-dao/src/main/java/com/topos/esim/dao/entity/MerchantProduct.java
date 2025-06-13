package com.topos.esim.dao.entity;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 商户的上架商品表，确定每个商户能售卖的商品；加入product_type，是为了以后方便扩展其他类型商品
 * @TableName merchant_product
 */
@Data
public class MerchantProduct extends BaseDomain {
    /**
     * id
     */
    private Long id;

    /**
     * 商户ID
     */
    private String merchantId;

    /**
     * esim_product.id
     */
    private Long productId;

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
    private Integer offShelve;


    private EsimProduct esimProduct;

}