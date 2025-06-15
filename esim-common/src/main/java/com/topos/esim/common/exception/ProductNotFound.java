package com.topos.esim.common.exception;

public class ProductNotFound extends BizException {
    private final static int CODE = 1003;
    private final static String MESSAGE = "Product not found or off shelve";

    public ProductNotFound() {
        super(CODE, MESSAGE);
    }
}
