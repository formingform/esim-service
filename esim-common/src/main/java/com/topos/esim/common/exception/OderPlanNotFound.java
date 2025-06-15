package com.topos.esim.common.exception;

public class OderPlanNotFound extends BizException {
    private final static int CODE = 1007;
    private final static String MESSAGE = "Oder plan not found";

    public OderPlanNotFound() {
        super(CODE, MESSAGE);
    }
}
