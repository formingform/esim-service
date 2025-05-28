package com.topos.esim.dao.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值订单
 * @TableName esim_order
 */
@Data
public class EsimOrder extends BaseDomain {
    @Schema(description="ID")
    private Long id;
    @Schema(description="接入用户API_KEY")
    private String apiKey;
    @Schema(description="客户端发起请求的唯一值，防止重放。可以是时间戳,随机数，订单号")
    private String nonce;
    @Schema(description="订单扣款的账户地址")
    private String fromAccount;
    @Schema(description="受益人账户地址")
    private String beneficialAccount;
    @Schema(description="国家代码")
    private String countryIso;
    @Schema(description="topup合约返回的订单号(bytes32)")
    private String contractOrderId;
    @Schema(description="产品变体代码")
    private String variantCode;
    @Schema(description="供应商价格, example: 9.9")
    private BigDecimal supplyPrice;
    @Schema(description="币别, example: CNY。不是固定的, 看我方销售人员和你们的沟通, 会给你方定个支付币别, 返回的就是这个支付币别")
    private String currency;
    @Schema(description="购买数量")
    private Integer qty;
    @Schema(description="金额小计, example: 19.9")
    private BigDecimal amount;
    @Schema(description="下单交易hash")
    private String createTxHash;
    @Schema(description="结算交易hash")
    private String settleTxHash;
    @Schema(description="退款交易hash")
    private String refundTxHash;
    @Schema(description="订单状态 INIT, PREPAID, SUBMITTED, RECHARGE_SUCCESS, RECHARGE_FAIL, CALL_COMPLETE, CALL_CANCEL, COMPLETED, CANCELED")
    private Status status;
    @Schema(description="订单状态描述")
    private String statusDesc;
    @Schema(description="通知状态")
    private Integer notifyStatus;
    @Schema(description="创建时间")
    private LocalDateTime createTime;
    @Schema(description="更新时间")
    private LocalDateTime updateTime;

    @Schema(description="套餐激活二维码")
    private OrderQrcode orderQrcode;

    public enum Status {
        INIT,
        PREPAID,
        PREPAY_FAIL,
        SUBMIT_SUCCESS,
        SUBMIT_FAIL,
        RECHARGE_SUCCESS,
        RECHARGE_FAIL,
        CALL_COMPLETE,
        CALL_CANCEL,
        COMPLETED,
        COMPLETE_FAIL,
        CANCELED,
        CANCEL_FAIL,
    }

}