package com.topos.esim.service.openapi.response;


import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SaleOrderLine {
    private String customer_order_line_ref;

    private String product_code;

    private String product_name;

    private boolean is_digital;

    //订单状态, todelivery-待发货, delivered-已发货, cancel-订单已取消
    private String status;

    private String description	;

    //累计发货数量
    private int delivered_qty	;

    //物流单号
    private String tracking_number	;

    //其他数据, 比如买卡时实际发货的UID, 买套餐时套餐的状态
    private List<Map<String, String>> data;
}
