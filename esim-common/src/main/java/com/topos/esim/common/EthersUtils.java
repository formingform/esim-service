package com.topos.esim.common;

import org.web3j.abi.TypeDecoder;
import org.web3j.abi.TypeEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.crypto.ECDSASignature;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Keys;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EthersUtils {
    private static final String MESSAGE_PREFIX = "\u0019Ethereum Signed Message:\n";

    public static String verifyMessage(String message, String signature) {
        return EthersUtils.recoverAddress(EthersUtils.hashMessage(message), signature);
    }

    public static String hashMessage(String message) {
        return Hash.sha3(
                Numeric.toHexStringNoPrefix(
                        (EthersUtils.MESSAGE_PREFIX + message.length() + message).getBytes(StandardCharsets.UTF_8)));
    }

    public static String recoverAddress(String digest, String signature) {
        Sign.SignatureData signatureData = EthersUtils.getSignatureData(signature);
        int header = 0;
        for (byte b : signatureData.getV()) {
            header = (header << 8) + (b & 0xFF);
        }
        if (header < 27 || header > 34) {
            return null;
        }
        int recId = header - 27;
        BigInteger key = Sign.recoverFromSignature(
                recId,
                new ECDSASignature(
                        new BigInteger(1, signatureData.getR()), new BigInteger(1, signatureData.getS())),
                Numeric.hexStringToByteArray(digest));
        if (key == null) {
            return null;
        }
        return ("0x" + Keys.getAddress(key)).trim();
    }

    private static Sign.SignatureData getSignatureData(String signature) {
        byte[] signatureBytes = Numeric.hexStringToByteArray(signature);
        byte v = signatureBytes[64];
        if (v < 27) {
            v += 27;
        }
        byte[] r = (byte[]) Arrays.copyOfRange(signatureBytes, 0, 32);
        byte[] s = (byte[]) Arrays.copyOfRange(signatureBytes, 32, 64);
        System.out.println("v:" + ( v & 0xFF));
        System.out.println("r:" + Numeric.toHexStringNoPrefix(r));
        System.out.println("s:" + Numeric.toHexStringNoPrefix(s));

        return new Sign.SignatureData(v, r, s);
    }



    public static void main2(String[] args) throws Exception {

       String receiveWithAuthorizationData = "0x000000000000000000000000d4ca549fcdd2430c0c93134cd0d7cd8424fa7e05000000000000000000000000954879cc1b0c9731ae1b8305a1a0f9155cfaa69e00000000000000000000000000000000000000000000000000000000058b114000000000000000000000000000000000000000000000000000000196d721e16000000000000000000000000000000000000000000000000000000196d72b0920f7aa0b06d4e2b956512e8eec67e554a60323d38e565b465b2cd85db53668cbb5000000000000000000000000000000000000000000000000000000000000001b10d6d86d7e36b07654b038e3390512c3eeed6987572e9758b940f8cb2cfaddf01d229276e17299c9bbd28f6afd668a644268b0afed6bbc7cf7bbe442c292e9e9";

       Address userAddress = TypeDecoder.decode(receiveWithAuthorizationData, Address.class);
       System.out.println("userAddress:" + userAddress.toString());

    }


}
