package com.topos.esim.common.exception;

public class SupplierCreateOrderFailed extends BizException {
    private final static int CODE = 999;
    private final static String MESSAGE = "supplier create order failed";

    public SupplierCreateOrderFailed() {
        super(CODE, MESSAGE);
    }

    public SupplierCreateOrderFailed(String reason) {
        super(CODE, reason);
    }
}
