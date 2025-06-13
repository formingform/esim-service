package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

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
     * 当前已同步的块高
     */
    private Long syncBlockNumber;

    /**
     * 充值合约地址
     */
    private String topupContract;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}