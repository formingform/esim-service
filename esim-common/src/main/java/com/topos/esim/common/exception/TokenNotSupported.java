package com.topos.esim.common.exception;

public class TokenNotSupported extends BizException {
    private final static int CODE = 1006;
    private final static String MESSAGE = "Token not supported";

    public TokenNotSupported() {
        super(CODE, MESSAGE);
    }
}
