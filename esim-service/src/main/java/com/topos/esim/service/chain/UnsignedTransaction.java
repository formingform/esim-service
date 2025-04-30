package com.topos.esim.service.chain;

import lombok.Data;
import org.web3j.crypto.RawTransaction;


@Data
public class UnsignedTransaction {
    /**
     * 原生交易
     */
    private RawTransaction rawTransaction;

    /**
     * 待签名的交易hash
     */
    private String txHashForSign;

    public static UnsignedTransaction create(RawTransaction rawTransaction, String txHashForSign) {
        UnsignedTransaction unsignedTransaction = new UnsignedTransaction();
        unsignedTransaction.setRawTransaction(rawTransaction);
        unsignedTransaction.setTxHashForSign(txHashForSign);
        return unsignedTransaction;
    }
}
