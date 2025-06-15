package com.topos.esim.common.exception;

public class PayCurrencyNotMatchWithProduct extends BizException {
    private final static int CODE = 1002;
    private final static String MESSAGE = "Pay currency do not match with product";

    public PayCurrencyNotMatchWithProduct() {
        super(CODE, MESSAGE);
    }
}
