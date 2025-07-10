package com.topos.esim.dao.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.topos.esim.common.enums.PayCurrency;
import lombok.Data;

/**
 * 商品订单，一个订单一个ESIM商品，也就是一个套餐
 * @TableName orders
 */
@Data
public class Orders {
    /**
     * ID
     */
    private Long id;


    /**
     * 商户ID
     */
    private String orderRef;


    /**
     * 商户ID
     */
    private String merchantId;

    /**
     * 商户的订单编号
     */
    private String merchantOrderRef;

    /**
     * 下单的账户地址
     */
    private String fromAccount;

    /**
     * esim_product.product_code
     */
    private String productCode;

    /**
     * 商品类别, 固定esim。
     */
    private String productType;

    /**
     * 下单的商品币种，来自esim_product.currency
     */
    private PayCurrency currency;

    /**
     * 应用端临售价格, 冗余，记录下单时的接入应用临售价格，example: 9.9，必须>=supply_price
     */
    private BigDecimal retailPrice;

    /**
     * 购买数量，缺省：1
     */
    private Integer qty;

    /**
     * 应用端临售金额小计, example: 26.9
     */
    private BigDecimal retailAmount;

    /**
     * 供应商价格, 冗余，记录下单时的渠道价格，example: 9.9
     */
    private BigDecimal supplyPrice;

    /**
     * 供应商金额小计, example: 19.9
     */
    private BigDecimal supplyAmount;

    /**
     * 充值合约返回的订单号(bytes32)
     */
    private String contractOrderId;

    /**
     * 下单交易hash
     */
    private String createTxHash;

    /**
     * 结算交易hash
     */
    private String settleTxHash;

    /**
     * 退款交易hash
     */
    private String refundTxHash;

    /**
     * 订单内部跟踪状态: INIT, PREPAY_SUCCESS, PREPAY_FAIL, SUBMIT_SUCCESS, SUBMIT_FAIL, RECHARGE_SUCCESS, RECHARGE_FAIL, CALL_COMPLETE, COMPLETE_FAIL, CALL_CANCEL, CANCEL_FAIL, COMPLETED, CANCELED
     */
    private Status status;

    /**
     * 状态描述，比如失败原因
     */
    private String statusDesc;

    /**
     * 订单状态变更回调接口
     */
    private String callbackUrl;

    /**
     * 查询供应商订单状态次数
     */
    private int querySupplierTimes;

    /**
     * 向供应商提交订单重试次数
     */
    private int  submitSupplierTimes;

    private int dataVersion;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;


    public enum Status {
        INIT,
        PREPAY_SUCCESS,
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