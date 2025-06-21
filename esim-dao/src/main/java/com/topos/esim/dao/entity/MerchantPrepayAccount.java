package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 商户的预付费账户
 * @TableName merchant_prepay_account
 */
@Data
public class MerchantPrepayAccount {
    /**
     * ID
     */
    private Long id;

    /**
     * merchant.merchant_id
     */
    private String merchantId;

    /**
     * token.id
     */
    private Integer tokenId;

    /**
     * token.id
     */
    private String kmsKeyId;


    /**
     * 商户的预付费账户
     */
    private String prepayAddress;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}