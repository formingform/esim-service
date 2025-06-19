package com.topos.esim.common.exception;

public class SubmitFailedCauseOderIdExist extends BizException {
    private final static int CODE = 999;
    private final static String MESSAGE = "submit order failed cause order id exist";

    public SubmitFailedCauseOderIdExist() {
        super(CODE, MESSAGE);
    }
}
