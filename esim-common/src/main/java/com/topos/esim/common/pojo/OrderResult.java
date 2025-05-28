package com.topos.esim.common.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class OrderResult {
    @Schema(title = "订单ID", description = "订单ID", example = "1")
    private long order_id;

    @Schema(title = "国家ISO编码", example = "CN")
    private String country_iso;

    @Schema(description = "受益人账户地址,用于交易所等渠道的预付费充值场景;如果是TopWallet接入,则为空", example = "0x00012")
    private String beneficial_account;

    @Schema(title = "充值总金额", description = "指的是USDT金额", example = "40.50")
    private String amount;

    @Schema(title = "币种", description = "套餐显示的本地货币金额，如：USDT 30.00", example = "USDT")
    private String currency;

    @Schema(title = "充值下单的交易HASH",  example = "0xc531291e1ac091c82765a84de5609aaa55f6735bc6ba24251e81accd04078e9a")
    private String tx_hash;

    @Schema(title = "充值订单的结果", description = "ON_PROCESSING:充值中，FAILED_ON_PREPAY:失败（预扣款失败）  FAILED_AND_REFUND_REQUIRED:失败（退款失败）这种情况需重新退款 FAILED:失败（退款成功） SUCCESS_AND_SETTLE_REQUIRED:成功（结算失败）这种情况需重新结算  SUCCESS:成功（结算成功）", example = "SUCCESS")
    private Status status;  //ON_PROCESSING:充值中，FAILED_ON_PREPAY:失败（预扣款失败）  FAILED_AND_REFUND_REQUIRED:失败（退款失败）这种情况需重新退款 FAILED:失败（退款成功） SUCCESS_AND_SETTLE_REQUIRED:成功（结算失败）这种情况需重新结算  SUCCESS:成功（结算成功）

    @Schema(title = "充值下单时间", description="毫秒时间戳", example = "1735715690000")
    private long create_time;

    @Schema(title = "二维码内容, 用于生成二维码图片", description="二维码内容, 用于生成二维码图片。只有status=SUCCESS的订单，才会有二维码。", example = "")
    private String qrcodeContent;


    public enum Status {
        ON_PROCESSING,
        FAILED_ON_PREPAY,
        FAILED_AND_REFUND_REQUIRED,
        FAILED,
        SUCCESS_AND_SETTLE_REQUIRED,
        SUCCESS
    }
}
