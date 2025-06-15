package com.topos.esim.common.exception;

public class MerchantPrepayAccountNotFound extends BizException {
    private final static int CODE = 1005;
    private final static String MESSAGE = "Merchant prepay account not found";

    public MerchantPrepayAccountNotFound() {
        super(CODE, MESSAGE);
    }
}
