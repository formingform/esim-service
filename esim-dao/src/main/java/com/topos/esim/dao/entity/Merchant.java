package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 接入商户表
 * @TableName merchant
 */
@Data
public class Merchant  {
    /**
     * 商户id，可以是UUID
     */
    private String merchantId;

    /**
     * 商户名称，如：TopWallet, KuCoin
     */
    private String merchantName;

    /**
     * 是否允许接入, true / false
     */
    private Boolean enable;

    /**
     * email地址
     */
    private String email;


    /**
     * 联系电话
     */
    private String phone;


    /**
     * 说明
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}