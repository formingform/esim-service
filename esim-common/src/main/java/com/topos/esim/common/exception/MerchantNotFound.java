package com.topos.esim.common.exception;

public class MerchantNotFound extends BizException {
    private final static int CODE = 1008;
    private final static String MESSAGE = "merchant not found";

    public MerchantNotFound() {
        super(CODE, MESSAGE);
    }

}
