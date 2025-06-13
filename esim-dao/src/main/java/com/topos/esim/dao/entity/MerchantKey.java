package com.topos.esim.dao.entity;

import java.time.LocalDateTime;

import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import lombok.Data;

import javax.annotation.Resource;

/**
 * 接入商户密钥配置
 * @TableName merchant_key
 */
@Data
public class MerchantKey extends BaseDomain {

    /**
     * id
     */
    private Long id;

    /**
     * merchant.merchant_id
     */
    private String merchantId;

    /**
     * PKCS#8格式的2024位长度，商户提供的RAS公钥，用于esim-topup对请求数据的验签
     */
    private String merchantPublicKey;

    /**
     * PKCS#8格式的2024位长度，esim-topup的RAS私钥，用于esim-topup对响应数据的签名,以及回调商户时对请求数据的签名
     */
    private String esimPrivateKey;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;



}