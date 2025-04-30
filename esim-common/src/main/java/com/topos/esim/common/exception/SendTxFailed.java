package com.topos.esim.common.exception;

public class SendTxFailed extends TxException {
    private final static int CODE = 2001;
    private final static String MESSAGE = "send tx error.";

    public SendTxFailed(String txHash) {
        super(CODE, MESSAGE, txHash);
    }

    public SendTxFailed(String msg, String txHash) {
        super(CODE, msg, txHash);
    }
}
