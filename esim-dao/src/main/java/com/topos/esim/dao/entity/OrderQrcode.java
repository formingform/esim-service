package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 购买的套餐的激活二维码
 * @TableName order_qrcode
 */
@Data
public class OrderQrcode extends BaseDomain {
    /**
     * esim_order.id
     */
    @Schema(description="订单ID")
    private Long esimOrderId;

    /**
     * 卡uid
     */
    @Schema(description="uid")
    private String uid;

    /**
     * 套餐编号
     */
    @Schema(description="planId")
    private String planId;

    /**
     * 一个包含所有二维码的页面
     */
    @Schema(description="一个包含所有二维码的页面")
    private String qrcodeUrl;

    /**
     * 二维码内容, 用于生成二维码图片
     */
    @Schema(description="二维码内容, 用于生成二维码图片")
    private String qrcodeContent;

    /**
     * 
     */
    @Schema(description="apn")
    private String apn;

    /**
     * 
     */
    @Schema(description="pin")
    private String pin;

    /**
     * 
     */
    @Schema(description="puk")
    private String puk;

    /**
     * example: 2025-04-13 16:42:01
     */
    @Schema(description="有效时间，example: 2025-04-13 16:42:01")
    private String validTime;

    /**
     * 套餐状态: waiting-待就绪, 表示套餐还未进入可激活状态; no_active-待激活, 表示套餐已进入可激活状态; actived-已激活; stoped-已关闭; succeed-交易成功
     */
    @Schema(description="套餐状态: waiting-待就绪, 表示套餐还未进入可激活状态; no_active-待激活, 表示套餐已进入可激活状态; actived-已激活; stoped-已关闭; succeed-交易成功")
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}