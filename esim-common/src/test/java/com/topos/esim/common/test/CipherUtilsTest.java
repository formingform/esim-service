package com.topos.esim.common.test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.Hash;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.web3j.crypto.Credentials;
import org.web3j.crypto.ECKeyPair;
import org.web3j.crypto.Keys;
import org.web3j.utils.Numeric;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

import static com.topos.esim.common.CipherUtils.signByPrivateKey;

public class CipherUtilsTest {

    @Test
    public void test_encrypt() throws Exception {
        String supplierAccessKey = "7f1d2bfe-5a8d-4560-a639-a479b36b4102";

        System.out.println("encryptedSupplierAccessKey:" + CipherUtils.encryptByDES(supplierAccessKey, "12345678"));
    }
    @Test
    public void test_verify_esim_keys() throws Exception {
        String plain = "{\"code\":0,\"data\":{\"total\":9,\"pageNo\":1,\"pageSize\":20,\"rows\":[{\"countryCode\":\"CN\",\"countryName\":\"China\"},{\"countryCode\":\"HK\",\"countryName\":\"Hong Kong\"},{\"countryCode\":\"ID\",\"countryName\":\"Indonesia\"},{\"countryCode\":\"KR\",\"countryName\":\"Korea (South)\"},{\"countryCode\":\"MO\",\"countryName\":\"Macao, SAR China\"},{\"countryCode\":\"MO\",\"countryName\":\"Macao\"},{\"countryCode\":\"MY\",\"countryName\":\"Malaysia\"},{\"countryCode\":\"SG\",\"countryName\":\"Singapore\"},{\"countryCode\":\"TH\",\"countryName\":\"Thailand\"}]}}";

        String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCgOxD86wVN2eY/g7hmngig4q/+mb4VeScZHHTuRWBlwzlWafbYyGfEQv/mGA9rT1XOMLE0cNAjbpF1Sjandk838Yx4eLes2XstDVjUTVBIhVZRi/ZPzgCDVhIDVZxGQRaskfC1xZp69rt9tDy2J8i9NsE5BPteFbecsA4OiGJwxQEapLjQumN6UMyd14RrS9x42YLd2LBEgvMrc6KGNqryZR8mntu3npB/DUUUyJmOsnzNKi9WgCBoQRm0yZqeijuAhh/l7SPs79nG7cdDh8cc1T+jj0lrrCHPYJeYNQULjlhu8MQ40RpCfgoGRigFu5YOSQprbcQi5rmINcf9u3M9AgMBAAECggEAB5QA6m6vePO2kafy7iWIyRqCPON8FkC9N5E9Otyx9wt77X6ZqRNCDHSnwjPpR3JrNOiKz60LPGBucD1C5vov5niIjn+/yM9zZYQqq0XUfM2TnCE8vyBXgrQCKkFftgHo5t9dzVcLxpzfQrjQy0OymTewUqL4mYX47Gf2OOaR6KfmwxbBaBUgn4yRnF2YbJAKfAdWjmh0syd6ZQbU8k8HGohFwAxlct2c0Xgtb3RlbOkBjEB3ts9bNPHOtCltOO1SWuW4WPuy//2RmHeyrQZgAyo6rGcrs6h161iWnE2cmbMTAWcDnywg/jQxiWo/HuZ8UrOTkn4VCtIO18WSAtHOIQKBgQDXVvKRQx8R7AS8viypGKqteR5JlWqap0Ia+uUowBGIwU+FVuLnzditVFjriWssAi5PJf6ZT56VnS6XKQWNHTXZIjBc3HJwBTUs6bghXdtWr+j5JfhBITDEWuw4ooyVpor+/yv9JUIKfn1yxXQqAAp7BVCYS7uohtiNlsYwRHfA3QKBgQC+fEXz603itcRZvmEyBGzNgeWWGIFRxDHCtWL8iFyWX2oxVz+OW9dFgZPdW1aHFC+RCaqg9EkB8QBa5ASiov0vdAefpLhru1uldlaDu+RIKKCNVGH3JYsHy7LHiyFyZ3StA7WiQm36EJAvKjVB+enpB+s6qiXmCwlf7ZM1KNcl4QKBgAHmMGl7kBCWZkxL2RT8tLSm9s9rU+9dPkYCpHbBiuYL3mmspH+q3xhYQBiDs8BFnKbyDNbJTvq+0iRfJj9iXJE3rfmDsDawtRFaVldk/oQ7NPDNluzsIAP7UU4GkPrY5yzsjzTCWVzCVNToTOf57B29pEJTmKoZ1lsZU1IlqHC5AoGBALTimiMI/csdxLlcGjw/C3sTsQsZdiRJZN97E+avLwz0yojUS1xKRmCQrfN0OvTG7GyUe12g3HtlemrVQLmYgUlAq8SjzSUwo9S6TWmHUT5cpinPScBB/IaIntryee6D474wWZkd8AWZGPJQ6IYgZkmN5Yit7pNHQ72+gx3mDHjBAoGASZvf+tPgw++Z3OSOzPBvVojYTwPPIQC7N3LC4h4yG3ayi6/KcYIx9+EQIY7e+GRzZsyDpa2IokpCetpXhbJLdZsZGCrdPczF3mqZHPZ+Kmx0WlKOkqx1FpHpfxgG0pZSSD2YuYOG2ZnR0IRxzyaavHlfyNnX2MC43vTyJtoc1AY=";

        String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAoDsQ/OsFTdnmP4O4Zp4IoOKv/pm+FXknGRx07kVgZcM5Vmn22MhnxEL/5hgPa09VzjCxNHDQI26RdUo2p3ZPN/GMeHi3rNl7LQ1Y1E1QSIVWUYv2T84Ag1YSA1WcRkEWrJHwtcWaeva7fbQ8tifIvTbBOQT7XhW3nLAODohicMUBGqS40LpjelDMndeEa0vceNmC3diwRILzK3Oihjaq8mUfJp7bt56Qfw1FFMiZjrJ8zSovVoAgaEEZtMmanoo7gIYf5e0j7O/Zxu3HQ4fHHNU/o49Ja6whz2CXmDUFC45YbvDEONEaQn4KBkYoBbuWDkkKa23EIua5iDXH/btzPQIDAQAB";

        String sign = CipherUtils.signByPrivateKey(plain, priKey);



        boolean ok = CipherUtils.verifyByPublicKey(plain, sign, pubKey);

        System.out.println("OK:"+ok);

        String planText = "Ki86pRHpdjnjTyoIfQIjCwXLeji9pV0WMfyfNPPNBK8=";

        System.out.println("KMS access key:" + CipherUtils.encryptByDES(planText, "12345678"));

        System.out.println("supplier callback access key:" + CipherUtils.encryptByDES("f4f27059-329a-47cb-ac5b-ddc485448e36", "12345678"));

    }

    @Test
    public void test_verify_merchant_keys() throws Exception {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        LocalDateTime now = LocalDateTime.now();

        System.out.println("Formatted UTC time: " + now.format(formatter));
/*
        System.out.println("hash1:" + Hash.MD5.checksum("554eb302-3a6d-4118-a7ea-08e1ec99c5e7"));
        System.out.println("hash2:" + Hash.MD5.checksum("554eb302-3a6d-4118-a7ea-08e1ec99c5e7-08e1ec99c5e7-08e1ec99c5e7-08e1ec99c5e7"));

        System.out.println("supply callback access key: "+ CipherUtils.decryptByDES("RuHWD9SSh/hBNZv9Qjdv01lLwqE4ysEwEbcsMBlzE68xU0bwz8n7Aw==", "12345678"));
*/

        /*String validTime = "2025-09-17 11:13:16";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime localDateTime = LocalDateTime.parse(validTime, formatter);


        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("UTC"));



        // 创建DateTimeFormatter对象
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        // 使用DateTimeFormatter格式化时间
        String formattedDateTime = zonedDateTime.format(formatter2);

        System.out.println("Formatted UTC time: " + formattedDateTime);
*/


        /*ECKeyPair ecKeyPair = Keys.createEcKeyPair();
        byte[] privateKeyBytes = Numeric.toBytesPadded(ecKeyPair.getPrivateKey(), 32);

        System.out.println("getAddress: " + Credentials.create(ecKeyPair).getAddress());
*/
        System.out.println("address:" + org.web3j.crypto.Keys.toChecksumAddress("0x7588a824561d610a8260888ff74ffeb2263d1fde"));

        //A3FE2C457BFC78CD544601F53BC77E4F
        System.out.println("hash:" + Hash.MD5.checksum("65c343ad-8d49-481a-badc-a5830b2fafa4"));

        //String plain = "{}";
        String plain = "{\"countryCode\":\"SG\",\"pageNo\":1,\"pageSize\":1000}";

        System.out.println("plain 256:"+StringUtils.substring(plain, 0 ,256));
        //商户的私钥
        String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCMUU2+lSCWAtRW912sDLAA/4GUxR/2UHrenss9K4RTayF1PBpppqat4ThriDFSkh0nXqlZ8N5kvzED+rLz17cI8AjM9zwN/lFNBAIYGaZMFkKBVp6xc7ACYuyQ8FVssiXc87nOniuZFsLwAS4qa+ClH3Gp1e0ypR40MSY54x475jnpMLzBuzmLCiLzZClwvKAfOIvUJP18B0eBHsg9NMzUq/9wfX+gXMa9is7iwr/Qm/yumfHIdbqjHMpUG+MVqQnxkVXQ4VjmpQVNrWPeVhTqOHgJ9zarkBnwgvP53VOIPPFRP4Otsxtjqr1cZXsxa1vr/y7gRK4oPdYeVJ9okpXBAgMBAAECggEAJausNha+NVfUHvbxIIAVfmcaKFEVyCCKJBs4kBcPQv/3bwxwQN37UKIu7fuV1keg6RFqYNmgMyb7J0jWY02N96nNiw1zA4S72fPSBhtYwIOXXjbdiuF2puVdAnprTK+1J5ENWLGxHbv1IM8IUF4+5MXA06o5sIeQyM1LKG5XjxfVvLgHvFJGB843+XhFFcH2Dikmc0FM9dJs4FONyHt452i6J5d0DRvpCoKHIxi7LI6c6ddGWFirSNcxcK87BBKOK4b05eedp/MmfArbhbruuEqGiizOrvbacmReWYtyhAhLVNuB7bQHfzrua95RbVZxFx68LpJk4g9hNm2ApoRgKwKBgQDAJuB3V0kcAbYAvtxKuUu+bhg8kyAbdw2zs6//NnB2BTCuhi3E9k7Sb7bRnDWTwzOtDGiqxJWYeV1RwLVpURJPAkaGZP5nybYlP+kt7t1iOjw2mDYFFPCJBfh1BpgR/YFYlPRUSbCSEbrnWitflnq1fbxWUpt2SjjRFKdiAXK6TwKBgQC68TgIEWC3Ohmq6g2Rs/hYR6hUIwrcHD/SZnLomXL2bPvKqkDkssVAx60Sv+Sirn5eimwdajhTjYv1vJa/6LkBqT1Jf3pVby/kkZlaS2u98EkYvr2uk4JSZgWzqK7SmxFkhyUWzE/syZFpWinozTgvrhKbtyCdvz4WjTDosUN67wKBgH8z/VrjrKFevJbHwtuwyOS6y06mcxXbfXWeGX+REWf/zZdrejcue0Wx8MvYZlt4WOhRE6Ug2IuEpHNvaGjc44rsTbXAe+5HSU5lfb8LpwDU3nGh1/kLQKTlD/Kgt+EI+iyjBxAZbEt2c02ekqIH4xnsr9ZRf1sSjYRT8O7fWIzfAoGBAIkqq1lIHvXyXJkK6W/qZKOp2Hn7yGEfHTktUM0YosDr0IixCbKE9bUFjhl+0a0IadLGsHOY18F+z548hURE51Kvsjd2oPWFAtgseSBGzMRuRcQxWI56z5nUIATmFXiUrVtcyjsDKPXuJJLvxGZ8Bej+ScsVwInepBj5+lQSlRfjAoGAXaerzIC4Y0ivM6rze+VroJR8ByhjuFU8oX8NBJDA7c5WnwR+l9pGviISqwxqs6MjSqXfxLZjHSxHFCeB6UNFpcZmZ0Y9OC9ro03iJkjT2aqkoJbXbhvNtSCiATog96Is1CTVBYb+PxvwLb4bqBHdgSAuYxoO8ef6Qq1pnyzDvsA=";
        //商户的公钥
        String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAjFFNvpUglgLUVvddrAywAP+BlMUf9lB63p7LPSuEU2shdTwaaaamreE4a4gxUpIdJ16pWfDeZL8xA/qy89e3CPAIzPc8Df5RTQQCGBmmTBZCgVaesXOwAmLskPBVbLIl3PO5zp4rmRbC8AEuKmvgpR9xqdXtMqUeNDEmOeMeO+Y56TC8wbs5iwoi82QpcLygHziL1CT9fAdHgR7IPTTM1Kv/cH1/oFzGvYrO4sK/0Jv8rpnxyHW6oxzKVBvjFakJ8ZFV0OFY5qUFTa1j3lYU6jh4Cfc2q5AZ8ILz+d1TiDzxUT+DrbMbY6q9XGV7MWtb6/8u4ESuKD3WHlSfaJKVwQIDAQAB";

        String sign = CipherUtils.signByPrivateKey(plain, priKey);
        System.out.println("sign:"+sign);

        //sign = "PiS2eMY7t/CMwlsrxId76jTd+Rj9dQU0HTVt4fDPbNomtqujT0SMgBy01FyvTo5CznMGN7f2iYk4wa0VOTpzBinADbvA7u9qfIbOaCoOS+xy4LdrGPCMTBTClVzDCvXhfkbQ8Z7XFM9x3AqR6ikqpfWXJaJMRLDzN7aKyGMTpfo+RO+OFMhxxJxzqtuQe5VuylyvFT+zb5uvMegmKil/RQm4YtCsuHjyUD6aOH8PSDTH9uMXnIZ0idkWNU3C0PjJ6RhA73JrupDcxyrxNm2W3tad/RGrTRGPCnPjn7FNUAOxQSzkwSabSR/xC24CSpjGGQ50FD8mX0cJLqny2EJjjg==";

        //sign = "PiS2eMY7t/CMwlsrxId76jTd+Rj9dQU0HTVt4fDPbNomtqujT0SMgBy01FyvTo5CznMGN7f2iYk4wa0VOTpzBinADbvA7u9qfIbOaCoOS+xy4LdrGPCMTBTClVzDCvXhfkbQ8Z7XFM9x3AqR6ikqpfWXJaJMRLDzN7aKyGMTpfo+RO+OFMhxxJxzqtuQe5VuylyvFT+zb5uvMegmKil/RQm4YtCsuHjyUD6aOH8PSDTH9uMXnIZ0idkWNU3C0PjJ6RhA73JrupDcxyrxNm2W3tad/RGrTRGPCnPjn7FNUAOxQSzkwSabSR/xC24CSpjGGQ50FD8mX0cJLqny2EJjjg==";
        boolean ok = CipherUtils.verifyByPublicKey(plain, sign, pubKey);

        System.out.println("OK:"+ok);

    }


    @Test
    public void test() throws Exception {
        //esim的私钥
        String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCgOxD86wVN2eY/g7hmngig4q/+mb4VeScZHHTuRWBlwzlWafbYyGfEQv/mGA9rT1XOMLE0cNAjbpF1Sjandk838Yx4eLes2XstDVjUTVBIhVZRi/ZPzgCDVhIDVZxGQRaskfC1xZp69rt9tDy2J8i9NsE5BPteFbecsA4OiGJwxQEapLjQumN6UMyd14RrS9x42YLd2LBEgvMrc6KGNqryZR8mntu3npB/DUUUyJmOsnzNKi9WgCBoQRm0yZqeijuAhh/l7SPs79nG7cdDh8cc1T+jj0lrrCHPYJeYNQULjlhu8MQ40RpCfgoGRigFu5YOSQprbcQi5rmINcf9u3M9AgMBAAECggEAB5QA6m6vePO2kafy7iWIyRqCPON8FkC9N5E9Otyx9wt77X6ZqRNCDHSnwjPpR3JrNOiKz60LPGBucD1C5vov5niIjn+/yM9zZYQqq0XUfM2TnCE8vyBXgrQCKkFftgHo5t9dzVcLxpzfQrjQy0OymTewUqL4mYX47Gf2OOaR6KfmwxbBaBUgn4yRnF2YbJAKfAdWjmh0syd6ZQbU8k8HGohFwAxlct2c0Xgtb3RlbOkBjEB3ts9bNPHOtCltOO1SWuW4WPuy//2RmHeyrQZgAyo6rGcrs6h161iWnE2cmbMTAWcDnywg/jQxiWo/HuZ8UrOTkn4VCtIO18WSAtHOIQKBgQDXVvKRQx8R7AS8viypGKqteR5JlWqap0Ia+uUowBGIwU+FVuLnzditVFjriWssAi5PJf6ZT56VnS6XKQWNHTXZIjBc3HJwBTUs6bghXdtWr+j5JfhBITDEWuw4ooyVpor+/yv9JUIKfn1yxXQqAAp7BVCYS7uohtiNlsYwRHfA3QKBgQC+fEXz603itcRZvmEyBGzNgeWWGIFRxDHCtWL8iFyWX2oxVz+OW9dFgZPdW1aHFC+RCaqg9EkB8QBa5ASiov0vdAefpLhru1uldlaDu+RIKKCNVGH3JYsHy7LHiyFyZ3StA7WiQm36EJAvKjVB+enpB+s6qiXmCwlf7ZM1KNcl4QKBgAHmMGl7kBCWZkxL2RT8tLSm9s9rU+9dPkYCpHbBiuYL3mmspH+q3xhYQBiDs8BFnKbyDNbJTvq+0iRfJj9iXJE3rfmDsDawtRFaVldk/oQ7NPDNluzsIAP7UU4GkPrY5yzsjzTCWVzCVNToTOf57B29pEJTmKoZ1lsZU1IlqHC5AoGBALTimiMI/csdxLlcGjw/C3sTsQsZdiRJZN97E+avLwz0yojUS1xKRmCQrfN0OvTG7GyUe12g3HtlemrVQLmYgUlAq8SjzSUwo9S6TWmHUT5cpinPScBB/IaIntryee6D474wWZkd8AWZGPJQ6IYgZkmN5Yit7pNHQ72+gx3mDHjBAoGASZvf+tPgw++Z3OSOzPBvVojYTwPPIQC7N3LC4h4yG3ayi6/KcYIx9+EQIY7e+GRzZsyDpa2IokpCetpXhbJLdZsZGCrdPczF3mqZHPZ+Kmx0WlKOkqx1FpHpfxgG0pZSSD2YuYOG2ZnR0IRxzyaavHlfyNnX2MC43vTyJtoc1AY=";

        System.out.println("DES prikey:" + CipherUtils.encryptByDES(priKey, "12345678"));

        //esim的公钥
        String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAoDsQ/OsFTdnmP4O4Zp4IoOKv/pm+FXknGRx07kVgZcM5Vmn22MhnxEL/5hgPa09VzjCxNHDQI26RdUo2p3ZPN/GMeHi3rNl7LQ1Y1E1QSIVWUYv2T84Ag1YSA1WcRkEWrJHwtcWaeva7fbQ8tifIvTbBOQT7XhW3nLAODohicMUBGqS40LpjelDMndeEa0vceNmC3diwRILzK3Oihjaq8mUfJp7bt56Qfw1FFMiZjrJ8zSovVoAgaEEZtMmanoo7gIYf5e0j7O/Zxu3HQ4fHHNU/o49Ja6whz2CXmDUFC45YbvDEONEaQn4KBkYoBbuWDkkKa23EIua5iDXH/btzPQIDAQAB";

        String plain = "abc-123";

        String sign = signByPrivateKey(plain, priKey);

        System.out.println("sign:" + sign);


        boolean verifyResult = verifyByPublicKey(plain, sign, pubKey);

        System.out.println("verifyResult:" + verifyResult);
    }

    public static String signByPrivateKey(byte[] data, byte[] priKey) throws Exception {
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance("SHA256withRSA");
        //用私钥初始化签名对象Signature
        signature.initSign(privateKey);
        //将待签名的数据传送给签名对象(须在初始化之后)
        signature.update(data);
        //返回签名结果字节数组
        byte[] sign = signature.sign();
        //返回Base64编码后的字符串
        return Base64.getEncoder().encodeToString(sign);
    }


    public static String signByPrivateKey(String plainData, String privateKeyBase64) throws Exception {
        return signByPrivateKey(plainData.getBytes(StandardCharsets.UTF_8), Base64.getDecoder().decode(privateKeyBase64));
    }

    public static boolean verifyByPublicKey(byte[] data, byte[] sign, byte[] pubKey) throws Exception {
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance("SHA256withRSA");
        //用公钥初始化签名对象,用于验证签名
        signature.initVerify(publicKey);
        //更新签名内容
        signature.update(data);
        //得到验证结果
        return signature.verify(sign);
    }


    public static boolean verifyByPublicKey(String plainData, String signBase64, String pubKeyBase64) throws Exception {
        return verifyByPublicKey(plainData.getBytes(StandardCharsets.UTF_8), Base64.getDecoder().decode(signBase64), Base64.getDecoder().decode(pubKeyBase64));
    }
}
