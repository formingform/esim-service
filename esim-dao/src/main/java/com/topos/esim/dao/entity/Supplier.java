package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 供应商表
 * @TableName supplier
 */
@Data
public class Supplier {
    /**
     * ID
     */
    private Integer id;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 供应商接口访问地址
     */
    private String accessUrl;

    /**
     * 供应商分配给esim-topup服务的接口访问access_id
     */
    private String accessId;

    /**
     * 供应商分配给esim-topup服务的接口访问access_key
     */
    private String accessKey;

    /**
     * esim-topup服务给供应商回调的access_id
     */
    private String callbackAccessId;

    /**
     * esim-topup服务给供应商回调的access_key
     */
    private String callbackAccessKey;

    private String productType;

    private Boolean enable;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}