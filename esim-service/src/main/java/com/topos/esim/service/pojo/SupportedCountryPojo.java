package com.topos.esim.service.pojo;

import com.topos.esim.dao.entity.ProductCountry;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Data
public class SupportedCountryPojo {
    @Schema(title = "国家代码，ISO标准2位代码")
    private String countryCode;

    @Schema(title = "国家名称")
    private String countryName;

    @Schema(title = "运营商名称")
    private String provider;

    @Schema(title = "网络", example = "4G/5G")
    private String network;

    @Schema(title = "是否支持热点共享")
    private boolean hotspotSharing;

    @Schema(title = "APN")
    private String apn;


    public static SupportedCountryPojo convert(com.topos.esim.dao.entity.ProductCountry productCountryDomain) {
        if (productCountryDomain == null) {
            return null;
        }
        SupportedCountryPojo pojo = new SupportedCountryPojo();
        pojo.countryCode = productCountryDomain.getCountryCode();
        pojo.countryName = productCountryDomain.getCountryName();
        pojo.provider = productCountryDomain.getProvider();
        pojo.network = productCountryDomain.getNetwork();
        pojo.hotspotSharing = productCountryDomain.getHotspotSharing();
        pojo.apn = productCountryDomain.getApn();
        return pojo;
    }

    public static List<SupportedCountryPojo> convert(List<ProductCountry> productCountryDomainList) {
        List<SupportedCountryPojo> pojoList = new ArrayList<>();


        if(CollectionUtils.isNotEmpty(productCountryDomainList)) {
            for (ProductCountry productCountryDomain : productCountryDomainList) {
                SupportedCountryPojo pojo = convert(productCountryDomain);
                pojoList.add(pojo);
            }
        }

        return pojoList;
    }
}
