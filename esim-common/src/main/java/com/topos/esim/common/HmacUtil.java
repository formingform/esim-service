package com.topos.esim.common;


import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.DatatypeConverter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * topos请求签名工具类
 *
 * @author Administrator
 */
@Slf4j
public class HmacUtil {


    private final static Charset UTF8 = StandardCharsets.UTF_8;

    public static String hmac256(String key, String msg) throws Exception {
        // 获取Mac实例并指定HmacSHA256算法
        Mac mac = Mac.getInstance("HmacSHA256");
        // 创建 SecretKeySpec实例 存储密钥信息 mac.getAlgorithm() 方法获取 Mac 实例使用的算法名称
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(UTF8), mac.getAlgorithm());
        // 密钥进行初始化
        mac.init(secretKeySpec);
        // 计算消息的 HmacSHA256 摘要值
        byte[] data = mac.doFinal(msg.getBytes(UTF8));
        // 将摘要值转换为十六进制字符串
        String hmac256Sign = DatatypeConverter.printHexBinary(data).toLowerCase();
        log.info("HmacSHA256 rawContent is [{}], key is [{}], hash result is [{}]", msg, key, hmac256Sign);
        return hmac256Sign;
    }


    public static String getStringToSign(Map<String, Object> params) {
        TreeMap<String, Object> treeMap = new TreeMap<>(params);
        StringBuilder s2s = new StringBuilder();
        for (String k : treeMap.keySet()) {
            if (StringUtils.hasText(k)) {
                Object value = params.get(k);
                if (value instanceof Map) {
                    continue;
                } else if (value instanceof List) {
                    continue;
                }
                if (Objects.nonNull(value) && org.apache.commons.lang3.StringUtils.isNotEmpty(value.toString())) {
                    s2s.append(k).append("=").append(params.get(k).toString()).append("&");
                }
            }
        }
        return s2s.substring(0, s2s.length() - 1);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }


    /*public static void main(String[] args) throws Exception {

        KeyPairGenerator keyPairGenerator = null;
        try {
            keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        System.out.println("key id:" + Hex.encodeHexString(Hash.sha3(keyPair.getPublic().getEncoded())));
        System.out.println("key secret:" + Hex.encodeHexString(Hash.sha3(keyPair.getPrivate().getEncoded())));


        final String appid = "5c0092efa8cbbd374c12a4cc4498cf7377ac2dd304151bf67c441cdbb43299c3";
        final String secretKey = "9b64e33854751ac86ebd032573564a4e921100d04e6b8d73a4888c9cfe913616";
        String timestamp = String.valueOf(System.currentTimeMillis());
        log.info("timestamp:{}",timestamp);

        Map<String, Object> map = new HashMap<>();
        // 实际调用需要更新参数，这里仅作为演示签名验证通过的例子
        map.put("txHash", "0xa8c4fbccf655cc58f04b50ed42011565d7773012b8f426e4030b9a0f3d39670f");
        map.put("timestamp", timestamp);
        map.put("appid", appid);

        String sign = getStringToSign(map);
        log.info("sign is {}", sign);

        String hmac256Sign = hmac256(secretKey, sign);
        log.info("hmac256Sign is {}", hmac256Sign);

    }*/

}
