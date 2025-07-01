package com.topos.esim.common.exception;

public class LowRetailPrice extends BizException {
    private final static int CODE = 1010;
    private final static String MESSAGE = "low retail price";

    public LowRetailPrice() {
        super(CODE, MESSAGE);
    }
}
