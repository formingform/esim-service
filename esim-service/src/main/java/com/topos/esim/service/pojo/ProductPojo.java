package com.topos.esim.service.pojo;

import com.topos.esim.dao.entity.RichMerchantProduct;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductPojo {

    @Schema(title = "商品编码")
    private String productCode;

    @Schema(title = "商品名称")
    private String productName;

    @Schema(title = "币种，目前支持：USDC", example = "USDC")
    private String currency;

    @Schema(title = "价格", example = "12.99")
    private BigDecimal retailPrice;

    @Schema(title = "天数", example = "5")
    private int days;

    @Schema(title = "流量，单位：MB", example = "10240")
    private String dataSize;

    @Schema(title = "套餐类型，Total / Daily")
    private String planType;

    @Schema(title = "流量用完后的限速", example = "128kbps")
    private String throttledSpeed;

    @Schema(title = "支持的国家信息", example = "包括运营商，网络等信息")
    private List<SupportedCountryPojo> supportedCountries;


    public static List<ProductPojo> convert(List<com.topos.esim.dao.entity.RichMerchantProduct> richMerchantProductList) {
        List<ProductPojo> pojoList = new ArrayList<>();

        if(CollectionUtils.isNotEmpty(richMerchantProductList)) {
            for (com.topos.esim.dao.entity.RichMerchantProduct richMerchantProductDomain : richMerchantProductList) {
                ProductPojo pojo = convert(richMerchantProductDomain);
                pojoList.add(pojo);
            }
        }

        return pojoList;
    }

    public static ProductPojo convert(RichMerchantProduct richMerchantProduct) {
        if(richMerchantProduct == null) {
            return null;
        }

        ProductPojo pojo = new ProductPojo();
        pojo.productCode = richMerchantProduct.getProductCode();
        pojo.productName = richMerchantProduct.getProductName();
        //pojo.currency = merchantProductDomain.getEsimProduct().getCurrency();

        //TODO: 先固定，后续在merchant_product中，增加一个字段：currency
        pojo.currency = "USDC";
        pojo.retailPrice = richMerchantProduct.getRetailPrice();
        pojo.days =  richMerchantProduct.getDays();
        pojo.dataSize =  richMerchantProduct.getDataSize();

        pojo.planType =  richMerchantProduct.getPlanType();
        pojo.throttledSpeed =  richMerchantProduct.getThrottledSpeed();

        pojo.supportedCountries = SupportedCountryPojo.convert(richMerchantProduct.getProductCountryList());

        return pojo;

    }
    public static ProductPojo convert(com.topos.esim.dao.entity.MerchantProduct merchantProductDomain) {
        if(merchantProductDomain == null) {
            return null;
        }
        ProductPojo pojo = new ProductPojo();
        pojo.productCode = merchantProductDomain.getEsimProduct().getProductCode();
        pojo.productName = merchantProductDomain.getEsimProduct().getProductName();
        //pojo.currency = merchantProductDomain.getEsimProduct().getCurrency();

        //TODO: 先固定，后续在merchant_product中，增加一个字段：currency
        pojo.currency = "USDC";
        pojo.retailPrice = merchantProductDomain.getRetailPrice();
        pojo.days =  merchantProductDomain.getEsimProduct().getDays();
        pojo.dataSize =  merchantProductDomain.getEsimProduct().getDataSize();

        pojo.planType =  merchantProductDomain.getEsimProduct().getPlanType();
        pojo.throttledSpeed =  merchantProductDomain.getEsimProduct().getThrottledSpeed();

        pojo.supportedCountries = SupportedCountryPojo.convert(merchantProductDomain.getEsimProduct().getProductCountryList());

        return pojo;
    }

    public static List<ProductPojo> convert2(List<com.topos.esim.dao.entity.MerchantProduct> merchantProductDomainList) {

        List<ProductPojo> pojoList = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(merchantProductDomainList)) {
            for (com.topos.esim.dao.entity.MerchantProduct merchantProductDomain : merchantProductDomainList) {
                ProductPojo pojo = convert(merchantProductDomain);
                pojoList.add(pojo);
            }
        }

        return pojoList;
    }


}
