package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 售卖产品变体
 * @TableName variant
 */
@Data
public class OriginVariant {
    /**
     * id
     */
    @Schema(title = "记录id", description = "", example = "1")
    private Long id;

    /**
     * productCode
     */
    @Schema(title = "产品编号", description = "", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String productCode;

    /**
     * 产品变体名称，example: Americas 10 countries-3G/4G-3GB, 128kbps+eSIM Carrier of 90 days
     */
    @Schema(title = "产品变体名称", description = "", example = "Americas 10 countries-3G/4G-3GB, 128kbps+eSIM Carrier of 90 days")
    private String variantName;

    /**
     * 产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3
     */
    @Schema(title = "产品变体编号", description = "用户下单时，使用的是产品变体编号", example = "93c398f7-735d-4b37-8c54-9278292c29a3")
    private String variantCode;

    /**
     * 供应商价格, example: 9.9
     */
    @Schema(title = "供应商价格", description = "供应商价格", example = "9.9")
    private BigDecimal supplyPrice;

    /**
     * 币别, example: CNY。不是固定的, 看我方销售人员和你们的沟通, 会给你方定个支付币别, 返回的就是这个支付币别
     */
    @Schema(title = "币别", description = "币别", example = "CNY")
    private String currency;

    private Boolean offShelve;
    /**
     * 创建时间
     */
    @Schema(title = "记录创建时间", description = "", example = "")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(title = "记录更新时间", description = "", example = "")
    private LocalDateTime updateTime;


    @Schema(title = "产品变体属性列表", description = "", example = "")
    private List<OriginVariantAttribute> variantAttributes;
}