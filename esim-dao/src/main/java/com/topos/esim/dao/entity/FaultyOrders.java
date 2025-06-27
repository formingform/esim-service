package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 异常订单表
 * @TableName faulty_orders
 */
@Data
public class FaultyOrders {
    /**
     * ID
     */
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 当前状态
     */
    private String currentStatus;

    /**
     * 下一个状态
     */
    private String nextStatus;

    /**
     * 描述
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