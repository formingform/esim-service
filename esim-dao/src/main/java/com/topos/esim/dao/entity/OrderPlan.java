package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单的ESIM卡套餐信息
 * @TableName order_plan
 */
@Data
public class OrderPlan extends BaseDomain {
    /**
     * ID
     */
    private Integer id;

    /**
     * orders.id
     */
    private Integer orderId;

    /**
     * 套餐编号
     */
    private String planId;

    /**
     * 购买时间(0时区)。example: 2025-04-13 16:42:01
     */
    private LocalDateTime buyDate;

    /**
     * 购买时间(0时区)。example: 2025-04-13 16:42:01
     */
    private LocalDateTime activeTime;

    /**
     * 购买时间(0时区)。example: 2025-04-13 16:42:01
     */
    private LocalDateTime expiryTime;

    /**
     * 总流量(MB)
     */
    private String dataSize;

    /**
     * 已用流量(MB)
     */
    private String usedSize;

    /**
     * 剩余流量(MB)
     */
    private String leftoverSize;

    /**
     * 套餐状态: waiting-待就绪, no_active-待激活, actived-已激活, stoped-已关闭
     */
    private String planState;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}