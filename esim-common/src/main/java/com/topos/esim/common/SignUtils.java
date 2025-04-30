package com.topos.esim.common;

import org.apache.commons.lang3.StringUtils;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;

public class SignUtils {
    /**
     * 以太坊自定义的签名消息都以以下字符开头
     * 参考 eth_sign in https://github.com/ethereum/wiki/wiki/JSON-RPC
     */
    public static final String PERSONAL_MESSAGE_PREFIX = "\u0019Ethereum Signed Message:\n";

    /**
     * 对签名消息，原始消息，账号地址三项信息进行认证，判断签名是否有效
     * @param hexSignature
     * @param message
     * @param address0x
     * @return
     */

    public static boolean validatePersonalSign(String hexSignature0x, String message, String address0x) throws SignatureException {
        //参考 eth_sign in https://github.com/ethereum/wiki/wiki/JSON-RPC
        // eth_sign
        // The sign method calculates an Ethereum specific signature with:
        //    sign(keccak256("\x19Ethereum Signed Message:\n" + len(message) + message))).
        //
        // By adding a prefix to the message makes the calculated signature recognisable as an Ethereum specific signature.
        // This prevents misuse where a malicious DApp can sign arbitrary data (e.g. transaction) and use the signature to
        // impersonate the victim.
        String prefix = PERSONAL_MESSAGE_PREFIX + message.length();
        byte[] messageHash = Hash.sha3((prefix + message).getBytes(StandardCharsets.UTF_8));

        BigInteger publicKey = Sign.signedMessageHashToKey(messageHash, Sign.signatureDataFromHex(hexSignature0x));

        return StringUtils.equalsIgnoreCase( address0x, "0x"+Keys.getAddress(publicKey));
    }
}
