package com.topos.esim.api.request;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.enums.PayCurrencyDeserializer;
import com.topos.esim.common.enums.PayType;
import com.topos.esim.common.enums.PayTypeDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Optional;

@Data
public class CreateOrderRequest {
    @Schema(description = "商户的订单编号，每个商户的每个订单必须唯一 ", example = "mer_order_001")
    @NotEmpty(message = "merchantOrderRef cannot be empty")
    private String merchantOrderRef;

    @Schema(description = "支付币种(大小写敏感），目前支持：USDC", example = "USDC")
    @NotNull(message = "payCurrency cannot be empty")
    private PayCurrency payCurrency;

    @Schema(description = "支付方式(大小写敏感），目前支持：PREPAY（预付费）/ EIP3009（钱包模式）", example = "EIP3009")
    @NotNull(message = "payType cannot be empty")
    private PayType payType;

    @Schema(description = "商品编码", example = "dddce962-3133-471b-b43b-f5d0d57320de")
    @NotEmpty(message = "productCode cannot be empty")
    private String productCode;

    @Schema(description = "钱包授权EIP3009合约代付款的交易签名", example = "0x1232321")
    private String receiveAuthorization;

    @Schema(description = "订单状态回调通知接口地址", example = "http(s)://ip:port/path")
    private String callBackUrl;






}
