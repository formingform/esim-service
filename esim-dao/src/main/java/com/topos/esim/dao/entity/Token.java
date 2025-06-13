package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 充值合约支持的token配置表
 * @TableName token
 */
@Data
public class Token extends BaseDomain {
    /**
     * ID，注意：在充值合约中，支持的token是用uint8标识的。刚好可以应用此ID
     */
    private Integer id;

    /**
     * network.id
     */
    private Integer networkId;

    /**
     * TOKEN名称，如：USDC
     */
    private String name;

    /**
     * TOKEN符号
     */
    private String symbol;

    /**
     * TOKEN小数位数
     */
    private Integer decimals;

    /**
     * TOKEN合约地址
     */
    private String contract;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}