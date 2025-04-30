package com.topos.esim.service.openapi.response;

import lombok.Data;

@Data
public class Qrcode {
    private String uid;
    private String plan_id;
    private String qrCodeContent;
    private String apn;
    private String pin;
    private String puk;
    //example: 2025-04-13 16:42:01
    private String validTime;
    //套餐状态: waiting-待就绪, 表示套餐还未进入可激活状态; no_active-待激活, 表示套餐已进入可激活状态; actived-已激活; stoped-已关闭; succeed-交易成功;
    private String state;

}
