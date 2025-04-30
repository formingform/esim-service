package com.topos.esim.service.openapi.response;

import lombok.Data;

import java.util.List;

@Data
public class SaleOrder {
    private String customer_order_ref;
    private List<SaleOrderLine> order_lines;
}
