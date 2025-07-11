package com.topos.esim.service.pojo;

import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrdersResultNotify;
import com.topos.esim.dao.entity.RichOrders;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class OrderStatusPojo {

    @Schema(description = "商户的订单编号")
    private String merchantOrderRef;

    @Schema(description = "订单状态")
    private OrdersResultNotify.NotifyStatus status;

    @Schema(description = "订单状态描述")
    private String description;

    @Schema(description = "订单创建时间（0时区）")
    private String createTime;

    @Schema(description = "订单结束时间（0时区）")
    private String finishTime;

    @Schema(description = "链上转账交易hash")
    private String createTxHash;

    @Schema(description = "如果订单失败，链上退款交易hash")
    private String refundTxHash;

    @Schema(description = "如果订单成功，订单中ESIM卡的二维码JSON对象")
    private QrCodePojo QrCode;

    final private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    public static OrderStatusPojo convertFromDynamicFields(RichOrders richOrderEntity) {
        if(richOrderEntity == null) {
            return null;
        }

        OrderStatusPojo pojo = new OrderStatusPojo();
        pojo.setMerchantOrderRef(richOrderEntity.getMerchantOrderRef());
        //pojo.setStatus(convertStatus(orderEntity.getStatus()));
        if(richOrderEntity.getLatestStatus() != null) {
            pojo.setStatus(OrdersResultNotify.NotifyStatus.valueOf(richOrderEntity.getLatestStatus()));
        }else {
            pojo.setStatus(OrdersResultNotify.NotifyStatus.PROCESSING);
        }
        pojo.setDescription(richOrderEntity.getStatusDesc());
        pojo.setCreateTime(richOrderEntity.getCreateTime().format(formatter));
        if(pojo.getStatus() == OrdersResultNotify.NotifyStatus.SUCCESS ||  pojo.getStatus() == OrdersResultNotify.NotifyStatus.FAILED_REFUNDED || pojo.getStatus() == OrdersResultNotify.NotifyStatus.FAILED_PAY_FAILED) {
            pojo.setFinishTime(richOrderEntity.getUpdateTime().format(formatter));
        }
        pojo.setCreateTxHash(richOrderEntity.getCreateTxHash());
        pojo.setRefundTxHash(richOrderEntity.getRefundTxHash());

        //只有完全成功的订单，用户才能得到二维码
        if(richOrderEntity.getStatus() == Orders.Status.COMPLETED) {
            pojo.setQrCode(QrCodePojo.convert(richOrderEntity.getQrcodeContent(), richOrderEntity.getQrcodeValidTime()));
        }

        return pojo;

    }

    public static OrderStatusPojo convert(Orders orderEntity, com.topos.esim.dao.entity.OrderQrcode orderQrcodeEntity) {
        if(orderEntity == null) {
            return null;
        }

        OrderStatusPojo pojo = new OrderStatusPojo();
        pojo.setMerchantOrderRef(orderEntity.getMerchantOrderRef());
        pojo.setStatus(OrdersResultNotify.convertStatus(orderEntity.getStatus()));
        pojo.setDescription(orderEntity.getStatusDesc());
        pojo.setCreateTime(orderEntity.getCreateTime().format(formatter));
        if(pojo.getStatus() == OrdersResultNotify.NotifyStatus.SUCCESS ||  pojo.getStatus() == OrdersResultNotify.NotifyStatus.FAILED_REFUNDED || pojo.getStatus() == OrdersResultNotify.NotifyStatus.FAILED_PAY_FAILED) {
            pojo.setFinishTime(orderEntity.getUpdateTime().format(formatter));
        }
        pojo.setCreateTxHash(orderEntity.getCreateTxHash());
        pojo.setRefundTxHash(orderEntity.getRefundTxHash());
        pojo.setQrCode(QrCodePojo.convert(orderQrcodeEntity));
        return pojo;

    }

}
