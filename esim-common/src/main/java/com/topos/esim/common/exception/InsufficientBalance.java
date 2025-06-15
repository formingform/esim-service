package com.topos.esim.common.exception;

public class InsufficientBalance extends BizException {
    private final static int CODE = 1001;
    private final static String MESSAGE = "Insufficient balance";

    public InsufficientBalance() {
        super(CODE, MESSAGE);
    }
}
