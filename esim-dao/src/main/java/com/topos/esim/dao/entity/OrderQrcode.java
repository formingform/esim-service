package com.topos.esim.dao.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 订单的ESIM卡的激活二维码
 * @TableName order_qrcode
 */
@Data
public class OrderQrcode extends BaseDomain {
    /**
     * ID
     */
    private Integer id;

    /**
     * orders.id
     */
    private Integer orderId;

    /**
     * 一个包含所有二维码的页面
     */
    private String qrcodeUrl;

    /**
     * 二维码内容, 用于生成二维码图片
     */
    private String qrcodeContent;

    /**
     * 有效时间(0时区)，套餐二维码生成后，需要在此时间内激活。example: 2025-04-13 16:42:01
     */
    private LocalDateTime validTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}