package com.topos.esim.dao.entity;

import com.alibaba.fastjson2.annotation.JSONField;
import lombok.Data;

/**
 * 国家表
 * @TableName country
 */
@Data
public class Country extends BaseDomain {
    /**
     * id
     */

    private Integer id;

    /**
     * 国家的2位标准ISO缩写
     */

    private String countryCode;

    /**
     * 国家名称
     */
    private String countryName;

    /**
     * 国家别称,多个别称用,隔开,不需区分大小写。产品name中的国家名称和产品属性中的国家不一致，解析网络信息用。比如Spain,Espana;Republic of Lithuania,Lithuania
     */
    private String alias;
}