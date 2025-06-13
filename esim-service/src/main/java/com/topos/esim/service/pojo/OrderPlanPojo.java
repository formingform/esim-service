package com.topos.esim.service.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class OrderPlanPojo {
    @Schema(description = "商户的订单编号")
    private String merchantOrderRef;

    @Schema(description = "套餐状态: waiting-待就绪， no_active-待激活， actived-已激活， stoped-已关闭")
    private String planState;

    @Schema(description = "激活时间（0时区）", example = "2024-08-01 12:00:00")
    private String activeTime;

    @Schema(description = "关闭时间（0时区）. 如果套餐还未关闭, 此字段值为预计关闭时间， 如果套餐已经关闭， 此字段值为实际关闭时间", example="2024-08-31 12:00:00")
    private String expiryTime;

    @Schema(description = "流量(MB)")
    private String dataSize;

    @Schema(description = "已用流量(MB)")
    private String usedSize;


    @Schema(description = "剩余流量(MB)")
    private String leftoverSize;


    public static OrderPlanPojo convert(String merchantOrderRef, com.topos.esim.dao.entity.OrderPlan orderPlan) {
        if(orderPlan == null) {
            return null;
        }

        OrderPlanPojo pojo = new OrderPlanPojo();

        pojo.merchantOrderRef = merchantOrderRef;
        pojo.planState = orderPlan.getPlanState();
        pojo.activeTime = orderPlan.getActiveTime();
        pojo.expiryTime = orderPlan.getExpiryTime();
        pojo.dataSize = orderPlan.getDataSize();
        pojo.usedSize = orderPlan.getUsedSize();
        pojo.leftoverSize = orderPlan.getLeftoverSize();
        return pojo;

    }

}
