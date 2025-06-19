package com.topos.esim.service.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class ProductSummaryPojo {
    @Schema(title = "国家编码", description = "ISO标准2位编码", example = "CN")
    private String countryCode;

    @Schema(title = "商品数量", description = "商品数量", example = "4")
    private int productCount;

    public static List<ProductSummaryPojo> convert(List<Map<String, Object>> merchantProductMapList) {
        List<ProductSummaryPojo> productSummaryPojoList = new ArrayList<>();
        for (Map<String, Object> map : merchantProductMapList) {
            ProductSummaryPojo productSummaryPojo = new ProductSummaryPojo();
            productSummaryPojo.setCountryCode((String)map.get("country_code"));
            productSummaryPojo.setProductCount(((Long)map.get("product_count")).intValue());
            productSummaryPojoList.add(productSummaryPojo);
        }
        return productSummaryPojoList;
    }
}
