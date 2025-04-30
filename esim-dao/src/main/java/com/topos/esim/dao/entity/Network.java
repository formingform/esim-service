package com.topos.esim.dao.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网络信息表
 * @TableName network
 */
@Data
public class Network extends BaseDomain {
    /**
     * id
     */
    private Integer id;

    /**
     * 区块链网络名称
     */
    private String name;

    /**
     * rcp地址
     */
    private String httpRpc;

    /**
     * 链id
     */
    private Long chainId;

    /**
     * 货币符号
     */
    private String symbol;

    /**
     * 区块浏览器
     */
    private String scanUrl;

    private String usdtContract;


    private String topupContract;

    /**
     * 0-不兼容，1-兼容
     */
    private Integer compatibilityEth;

    /**
     * 当前已同步的块高
     */
    private Long syncBlockNumber;

    /**
     * 当前链上的块高
     */
    private Long chainBlockNumber;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}