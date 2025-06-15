package com.topos.esim.common.exception;

public class OrderNotFound extends BizException {
    private final static int CODE = 1004;
    private final static String MESSAGE = "Order not found";

    public OrderNotFound() {
        super(CODE, MESSAGE);
    }
}
