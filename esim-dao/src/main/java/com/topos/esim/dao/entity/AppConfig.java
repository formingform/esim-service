package com.topos.esim.dao.entity;

import lombok.Data;

/**
 * 应用配置
 * @TableName app_config
 */
@Data
public class AppConfig extends BaseDomain {
    /**
     * MD5-hmacsha256密钥公钥HEX
     */
    private String apiKey;

    /**
     * 调用应用名称，如KuCoin交易所应用, TopWallet手机钱包应用
     */
    private String appName;

    /**
     * MD5-hmacsha256密钥私钥HEX
     */
    private String apiSecret;

    /**
     * 渠道预付费账户
     */
    private String prepaidAddress;

    /**
     * 渠道预付费账户在KMS的key_id
     */
    private String kmsKeyId;

    /**
     * 结果回调通知地址，如果没有配置，则不用回调
     */
    private String callBackUrl;

}