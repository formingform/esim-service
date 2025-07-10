package com.topos.esim.service.openapi.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SaleOrder {
    private String customer_order_ref;
    private BigDecimal amount_total;
    private List<SaleOrderLine> order_lines;
}
