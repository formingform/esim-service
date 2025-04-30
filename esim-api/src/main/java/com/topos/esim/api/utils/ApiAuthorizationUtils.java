package com.topos.esim.api.utils;

import com.topos.esim.common.HmacUtil;

public class ApiAuthorizationUtils {
    /**
     * 客户端生成签名.
     *
     * @param akiKey     标记唯一第三方应用
     * @param apiSecret    密钥
     * @param timestamp 时间戳
     * @param nonce     随机数
     * @return 验签
     */
    public static String generateSignature(String akiKey, String apiSecret, long timestamp, long nonce, String requestPlainText) {

        try {
            // 构造待签名的字符串
            String plainText = new StringBuilder()
                    .append(akiKey)
                    .append(String.valueOf(timestamp))
                    .append(String.valueOf(nonce))
                    .append(requestPlainText).toString();
            return HmacUtil.hmac256(apiSecret, plainText);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    /**
     * 验证客户端签名.
     *
     * @param akiKey           appId
     * @param apiSecret          secret
     * @param timestamp       时间戳
     * @param nonce           随机数
     * @param clientSignature 客户端验签
     * @return 是否验证成功
     */
    public static Boolean verifySignature(String akiKey, String apiSecret, Long timestamp, String nonce, String requestPlainText, String clientSignature) {

        if (!ApiAuthorizationUtils.isTimestampValid(timestamp)) {
            return false;
        }

        try {
            // 构造待签名的字符串
            // 构造待签名的字符串
            String plainText = new StringBuilder()
                    .append(akiKey)
                    .append(String.valueOf(timestamp))
                    .append(nonce)
                    .append(requestPlainText).toString();

            // 使用HMAC-SHA256进行签名
            String signed = HmacUtil.hmac256(apiSecret, plainText);
            return signed.equals(clientSignature);
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify signature", e);
        }
    }

    /**
     * 验证时间有效性（5分钟内有效）.
     *
     * @param timestamp timestamp
     * @return 是否有效
     */
    public static boolean isTimestampValid(long timestamp) {
        long currentTime = System.currentTimeMillis();
        long timeDiff = Math.abs(currentTime - timestamp);
        return timeDiff <= 5 * 60 * 1000;
    }
}
