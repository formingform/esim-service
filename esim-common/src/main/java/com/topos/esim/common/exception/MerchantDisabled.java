package com.topos.esim.common.exception;

public class MerchantDisabled extends BizException {
    private final static int CODE = 1009;
    private final static String MESSAGE = "merchant disabled";

    public MerchantDisabled() {
        super(CODE, MESSAGE);
    }
}
