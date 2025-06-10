package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单状态通知记录表
 * @TableName orders_final_result_notify
 */
@Data
public class OrdersFinalResultNotify extends BaseDomain {
    /**
     * ID
     */
    private Integer id;

    /**
     * orders.id
     */
    private Integer orderId;

    /**
     * 通知类型：order
     */
    private String type;

    /**
     * 需要通知的订单状态,通知类型=order时：PAY_FAILED, SUCCESS, FAILED
     */
    private String status;

    /**
     * 通知状态, 0=未通知, 1=已通知， 2=忽略
     */
    private Integer notifyResult;

    /**
     * 通知次数
     */
    private Integer retryTimes;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}