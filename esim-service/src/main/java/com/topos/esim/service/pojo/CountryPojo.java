package com.topos.esim.service.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;


@Data
public class CountryPojo {

    /**
     * 国家的标准缩写
     */
    @Schema(title = "国家编码", description = "ISO标准2位编码", example = "CN")
    private String countryCode;

    /**
     * 国家名称
     */
    @Schema(title = "国家名称", example = "China")
    private String countryName;



    public static CountryPojo convert(com.topos.esim.dao.entity.Country countryDomain){
        if(countryDomain == null) {
            return null;
        }
        CountryPojo countryPojo = new CountryPojo();
        countryPojo.countryCode = countryDomain.getCountryCode();
        countryPojo.countryName = countryDomain.getCountryName();
        return countryPojo;
    }

    public static List<CountryPojo> convert(List<com.topos.esim.dao.entity.Country> countryDomainList) {
        List<CountryPojo> pojoList = new ArrayList<>();

        if(CollectionUtils.isNotEmpty(countryDomainList)) {
            for (com.topos.esim.dao.entity.Country country : countryDomainList) {
                CountryPojo pojo = convert(country);
                pojoList.add(pojo);
            }
        }

        return pojoList;
    }
}