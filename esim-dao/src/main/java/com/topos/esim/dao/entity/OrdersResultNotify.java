package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单状态通知记录表
 * @TableName orders_final_result_notify
 */
@Data
public class OrdersResultNotify {
    /**
     * ID
     */
    private Long id;

    /**
     * orders.id
     */
    private Long orderId;

    /**
     * 通知类型：order
     */
    private String type;

    /**
     * 需要通知的订单状态,通知类型=order时：PAY_FAILED, SUCCESS, FAILED
     */
    private NotifyStatus status;

    /**
     * 通知状态, 0=未通知, 1=已通知， 2=忽略
     */
    private NotifyResult notifyResult;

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

    public enum NotifyStatus {
        PROCESSING, //处理中
        FAILED_PAY_FAILED, //失败（支付失败）
        FAILED_REFUNDING, //失败（正在退款）
        FAILED_REFUNDED, //失败（退款成功）
        SUCCESS //成功
    }



    public static OrdersResultNotify.NotifyStatus convertStatus(Orders.Status status) {
        if (Orders.Status.COMPLETED == status) {
            return OrdersResultNotify.NotifyStatus.SUCCESS;
        } else if (Orders.Status.PREPAY_FAIL == status) {
            return OrdersResultNotify.NotifyStatus.FAILED_PAY_FAILED;
        } else if (Orders.Status.RECHARGE_FAIL == status || Orders.Status.CALL_CANCEL == status || Orders.Status.CANCEL_FAIL == status) {
            return OrdersResultNotify.NotifyStatus.FAILED_REFUNDING;
        } else if (Orders.Status.CANCELED == status) {
            return OrdersResultNotify.NotifyStatus.FAILED_REFUNDED;
        }else{
            return OrdersResultNotify.NotifyStatus.PROCESSING;
        }
    }




    public enum NotifyResult {
        TOBE,
        DONE,
        IGNORE;
    }

}