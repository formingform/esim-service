package com.topos.esim.common.exception;

public class TxException extends BizException{
    private String txHash;


    public String getTxHash(){
        return txHash;
    }

    public TxException(int errorCode, String message, String txHash, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(errorCode, message, cause, enableSuppression, writableStackTrace);
        this.txHash = txHash;
    }

    public TxException(String message, String txHash) {
        super(message);
        this.txHash = txHash;
    }

    public TxException(int errorCode, String txHash) {
        super(errorCode);
        this.txHash = txHash;
    }

    public TxException(int errorCode, String message, String txHash) {
        super(errorCode, message);
        this.txHash = txHash;
    }

    public TxException(int errorCode, String message, Throwable cause, String txHash) {
        super(errorCode, message, cause);
        this.txHash = txHash;
    }

    public TxException(int errorCode, Throwable cause, String txHash) {
        super(errorCode, cause);
        this.txHash = txHash;
    }

    public TxException(String txHash) {
        this.txHash = txHash;
    }


}
