package com.topos.esim.common;

import org.web3j.abi.TypeEncoder;
import org.web3j.abi.datatypes.*;

import java.nio.charset.StandardCharsets;

public class AbiUtils {

    public static String encodePacked(Type... values) {
        StringBuilder builder = new StringBuilder();
        for (Type value : values) {
            builder.append(removePadding(TypeEncoder.encode(value), value));
        }
        return builder.toString();
    }

    public static String encode(Type... values) {
        StringBuilder builder = new StringBuilder();
        for (Type value : values) {
            builder.append(TypeEncoder.encode(value));
        }
        return builder.toString();
    }




    public static String removePadding(String encodedValue, Type parameter) {
        if (parameter instanceof NumericType) {
            return !(parameter instanceof Ufixed) && !(parameter instanceof Fixed) ? encodedValue.substring(64 - ((NumericType)parameter).getBitSize() / 4, 64) : encodedValue;
        } else if (parameter instanceof Address) {
            return encodedValue.substring(64 - ((Address)parameter).toUint().getBitSize() / 4, 64);
        } else if (parameter instanceof Bool) {
            return encodedValue.substring(62, 64);
        } else if (parameter instanceof Bytes) {
            return encodedValue.substring(0, ((BytesType)parameter).getValue().length * 2);
        } else if (parameter instanceof Utf8String) {
            int length = ((Utf8String)parameter).getValue().getBytes(StandardCharsets.UTF_8).length;
            return encodedValue.substring(64, 64 + length * 2);
        } else if (parameter instanceof DynamicBytes) {
            return encodedValue.substring(64, 64 + ((DynamicBytes)parameter).getValue().length * 2);
        } else {
            throw new UnsupportedOperationException("Type cannot be encoded: " + parameter.getClass());
        }
    }
}
