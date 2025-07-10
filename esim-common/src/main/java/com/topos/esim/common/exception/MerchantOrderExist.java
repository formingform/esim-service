package com.topos.esim.common.exception;

public class MerchantOrderExist extends BizException {
    private final static int CODE = 1012;
    private final static String MESSAGE = "merchant order exist";

    public MerchantOrderExist() {
        super(CODE, MESSAGE);
    }
}