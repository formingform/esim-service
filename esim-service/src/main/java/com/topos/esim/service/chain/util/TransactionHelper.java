package com.topos.esim.service.chain.util;

import org.web3j.crypto.Hash;
import org.web3j.crypto.RawTransaction;
import org.web3j.crypto.Sign;
import org.web3j.crypto.TransactionEncoder;
import org.web3j.rlp.RlpEncoder;
import org.web3j.rlp.RlpList;
import org.web3j.rlp.RlpType;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;


public class TransactionHelper extends TransactionEncoder {

    public static RawTransaction createRawTransaction(BigInteger nonce, BigInteger gasPrice, BigInteger gasLimit,
                                                      String to, String data) {
        return createRawTransaction(nonce, gasPrice, gasLimit, to, BigInteger.ZERO, data);
    }

    public static RawTransaction createRawTransaction(BigInteger nonce, BigInteger gasPrice, BigInteger gasLimit,
                                                      String to, BigInteger value, String data) {
        return RawTransaction.createTransaction(nonce, gasPrice, gasLimit, to, value, data);
    }

    public static byte[] encode(RawTransaction rawTransaction, Sign.SignatureData signatureData) {
        List<RlpType> values = asRlpValues(rawTransaction, signatureData);
        RlpList rlpList = new RlpList(values);
        return RlpEncoder.encode(rlpList);
    }

    /**
     * Get the transaction hash value used for signing.
     *
     * @param transaction The raw transaction information.
     * @param chainId     The chain ID.
     * @return Transaction hash that needs to be signed.
     */
    public static String getTransactionHashForSign(RawTransaction transaction, long chainId) {
        byte[] encodedTransaction = encode(transaction, chainId);
        return Numeric.toHexString(Hash.sha3(encodedTransaction));
    }

    /**
     * Get the signed transaction.
     *
     * @param transaction   The raw transaction information.
     * @param chainId       The chain ID.
     * @param signatureData Transaction signature returned from KMS.
     * @return Signed transaction information.
     */
    public static String getSignedTransaction(RawTransaction transaction, long chainId,
                                              Sign.SignatureData signatureData) {
        Sign.SignatureData eip155SignatureData = createEip155SignatureData(signatureData, chainId);
        byte[] signedMessage = encode(transaction, eip155SignatureData);
        return Numeric.toHexString(signedMessage);
    }

    public static Sign.SignatureData getSignatureData(String signature) {
        byte[] sign = Numeric.hexStringToByteArray(signature);
        return new Sign.SignatureData((byte) (sign[64] + 27), Arrays.copyOfRange(sign, 0, 32),
                Arrays.copyOfRange(sign, 32, 64));
    }

    public static String getTransactionHash(String hexTransaction) {
        return Hash.sha3(hexTransaction);
    }
}
