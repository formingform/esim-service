package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * KMS账户表
 * @TableName kms_account
 */
@Data
public class KmsAccount extends BaseDomain {
    /**
     * id
     */
    private Long id;

    /**
     * KMS key id
     */
    private String kmsKeyId;

    /**
     * 账户地址
     */
    private String address;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}