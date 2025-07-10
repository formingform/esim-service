package com.topos.esim.common.exception;

public class SupplierOrderExist extends BizException {
    private final static int CODE = 1011;
    private final static String MESSAGE = "supplier order exist";

    public SupplierOrderExist() {
        super(CODE, MESSAGE);
    }
}
