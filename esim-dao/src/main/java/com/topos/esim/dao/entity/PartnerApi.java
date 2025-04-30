package com.topos.esim.dao.entity;

import lombok.Data;

/**
 * 业务合作渠道商api
 * @TableName partner_api
 */
@Data
public class PartnerApi extends BaseDomain {
    /**
     * ID
     */
    private Integer id;

    /**
     * 合作渠道商ID
     */
    private Integer partnerId;

    /**
     * api名称
     */
    private String apiName;

    /**
     * api URL
     */
    private String apiUrl;
}