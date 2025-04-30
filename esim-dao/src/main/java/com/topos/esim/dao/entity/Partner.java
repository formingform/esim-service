package com.topos.esim.dao.entity;

import lombok.Data;

/**
 * 业务合作渠道商
 * @TableName partner
 */
@Data
public class Partner extends BaseDomain {
    /**
     * ID
     */
    private Integer id;

    /**
     * 合作渠道商名称
     */
    private String name;

    /**
     * 访问ID
     */
    private String accessId;

    /**
     * 访问密钥
     */
    private String accessKey;

    /**
     * 访问的base_url
     */
    private String accessBaseUrl;

    /**
     * USDT收款地址
     */
    private String usdtRecipientAddress;

    /**
     * USDC收款地址
     */
    private String usdcRecipientAddress;

    /**
     * 结果回调通知地址，如果没有配置，则不用回调
     */
    private String callBackUrl;
}