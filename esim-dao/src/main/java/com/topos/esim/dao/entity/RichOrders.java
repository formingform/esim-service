package com.topos.esim.dao.entity;

import cn.hutool.db.sql.Order;
import com.topos.esim.common.enums.PayCurrency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品订单，一个订单一个ESIM商品，也就是一个套餐
 * @TableName orders
 */
@Data
public class RichOrders extends Orders {
    private String qrcodeContent;
    private String qrcodeValidTime;
    private String latestStatus;
    private Long maxNotifyId;
}