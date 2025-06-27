package com.topos.esim.common;

import org.apache.commons.lang3.StringUtils;
import org.web3j.abi.*;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
import org.web3j.utils.Numeric;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class AbiUtils {


    /**
     * ABI压缩编码,对应的solidity代码是:
     * abi.encodePacked(vm.toString(block.timestamp), vm.toString(block.number), vm.toString(salt))
     * @param values
     * @return
     */
    public static String encodePacked(Type... values) {
        StringBuilder builder = new StringBuilder();
        for (Type value : values) {
            builder.append(removePadding(TypeEncoder.encode(value), value));
        }
        return builder.toString();
    }



    /**
     *  ABI编码,对应的solidity代码是:
     *  abi.encode(ReceiveWithAuthorizationTypeHash, _from, _to, _value, _validAfter, _validBefore, _nonce)
     * @param values
     * @return
     */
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


    /**
     *
     * encode()的逆过程
     * 相当于知道了encode()的结果,也知道encode()的每个参数的类型,来解码得到没参数的具体值
     *
     * String receiveAuthorizationData = "0x000000000000000000000000d97f0d2537800bfbb78d9d7cf087f4a397cbcc3b000000000000000000000000c01b812734f6e662b7bafdfbfa86e643ff2b49c7000000000000000000000000000000000000000000000000000000000010c8e000000000000000000000000000000000000000000000000000000196eb7cecb800000000" +
     *                 "000000000000000000000000000000000000000000000196eb86147811aca9745788c15d3898b67213a5170ae5f5d425f30923b1e1b3f3e14063ae6c000000000000000000000000000000000000000000000000000000000000001c62c564493fdef7e36d9b8ae4e6923b90fe6217d0fe373900397372285d59ee95209c94004fca5e815b8a42e1767371cba0fa31e97ca9aa83554c6b4971260f32";
     *
     *
     *         List<?> decoded = AbiUtils.decode(receiveAuthorizationData, Address.DEFAULT, Address.DEFAULT, Uint256.DEFAULT);
     *
     *         Address _from = (Address) decoded.get(0);    // 0x位置
     *         Address to = (Address) decoded.get(1);       // 32位置
     *         Uint256 value = (Uint256) decoded.get(2);
     *
     * @param hexData
     * @param solidityTypes
     * @return
     */
    public static List<?> decode(String hexData, Type... solidityTypes) {
        List<TypeReference<?>> typeReferenceList = new ArrayList<>();

        for (Type type : solidityTypes) {
            typeReferenceList.add(TypeReference.create(type.getClass()));
        }

        List<?> decoded = FunctionReturnDecoder.decode(
                hexData,
                Utils.convert(typeReferenceList)
        );

        return decoded;
    }

    /**
     *
     * @param functionSignature 方法签名：如：Error(string)
     * @return hex,0x开头，4个字节
     */
    public static String getFunctionSelector(String functionSignature){
        // 1. 定义原始函数签名
        //String functionSignature = "Error(string)";

        // 2. 计算 Keccak-256 哈希
        byte[] hashBytes = org.web3j.crypto.Hash.sha3(functionSignature.getBytes());
        String keccakHash = Numeric.toHexString(hashBytes); // 完整哈希值
        // 3. 截取前4字节（8位十六进制字符）
        // "0x" + 8字符
        return keccakHash.substring(0, 10);
    }


    /*public static void main(String[] args) throws ExecutionException, InterruptedException {
        List<TypeReference<org.web3j.abi.datatypes.Type>> revertReasonType = Collections.singletonList((TypeReference<Type>) TypeReference.create(AbiTypes.getType("string")));

        String error_data = "0x08c379a00000000000000000000000000000000000000000000000000000000000000020000000000000000000000000000000000000000000000000000000000000006408c379a00000000000000000000000000000000000000000000000000000000000000020000000000000000000000000000000000000000000000000000000000000001845434453413a20696e76616c6964207369676e6174757265000000000000000000000000000000000000000000000000000000000000000000000000";

        String hexRevertReason = StringUtils.substringAfter(error_data,"0x08c379a0");
        hexRevertReason = StringUtils.substringAfter(hexRevertReason,"08c379a0");

        List<Type> decoded = FunctionReturnDecoder.decode(hexRevertReason, revertReasonType);
        Utf8String decodedRevertReason = (Utf8String)decoded.get(0);



        System.out.println("decodedRevertReason: " + decodedRevertReason.getValue());
    }*/
}
