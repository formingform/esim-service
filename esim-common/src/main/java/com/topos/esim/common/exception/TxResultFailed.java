package com.topos.esim.common.exception;

public class TxResultFailed extends TxException{
    private final static int CODE = 2002;
    private final static String MESSAGE = "tx result failed.";

    public TxResultFailed(String txHash) {
        super(CODE, MESSAGE, txHash);
    }

    public TxResultFailed(String msg, String txHash) {
        super(CODE, msg, txHash);
    }
}
