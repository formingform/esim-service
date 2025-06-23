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
    public void test_verify_esim_keys() throws Exception {
        String plain = "{\"code\":0,\"data\":{\"total\":9,\"pageNo\":1,\"pageSize\":20,\"rows\":[{\"countryCode\":\"CN\",\"countryName\":\"China\"},{\"countryCode\":\"HK\",\"countryName\":\"Hong Kong\"},{\"countryCode\":\"ID\",\"countryName\":\"Indonesia\"},{\"countryCode\":\"KR\",\"countryName\":\"Korea (South)\"},{\"countryCode\":\"MO\",\"countryName\":\"Macao, SAR China\"},{\"countryCode\":\"MO\",\"countryName\":\"Macao\"},{\"countryCode\":\"MY\",\"countryName\":\"Malaysia\"},{\"countryCode\":\"SG\",\"countryName\":\"Singapore\"},{\"countryCode\":\"TH\",\"countryName\":\"Thailand\"}]}}";

        String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCgOxD86wVN2eY/g7hmngig4q/+mb4VeScZHHTuRWBlwzlWafbYyGfEQv/mGA9rT1XOMLE0cNAjbpF1Sjandk838Yx4eLes2XstDVjUTVBIhVZRi/ZPzgCDVhIDVZxGQRaskfC1xZp69rt9tDy2J8i9NsE5BPteFbecsA4OiGJwxQEapLjQumN6UMyd14RrS9x42YLd2LBEgvMrc6KGNqryZR8mntu3npB/DUUUyJmOsnzNKi9WgCBoQRm0yZqeijuAhh/l7SPs79nG7cdDh8cc1T+jj0lrrCHPYJeYNQULjlhu8MQ40RpCfgoGRigFu5YOSQprbcQi5rmINcf9u3M9AgMBAAECggEAB5QA6m6vePO2kafy7iWIyRqCPON8FkC9N5E9Otyx9wt77X6ZqRNCDHSnwjPpR3JrNOiKz60LPGBucD1C5vov5niIjn+/yM9zZYQqq0XUfM2TnCE8vyBXgrQCKkFftgHo5t9dzVcLxpzfQrjQy0OymTewUqL4mYX47Gf2OOaR6KfmwxbBaBUgn4yRnF2YbJAKfAdWjmh0syd6ZQbU8k8HGohFwAxlct2c0Xgtb3RlbOkBjEB3ts9bNPHOtCltOO1SWuW4WPuy//2RmHeyrQZgAyo6rGcrs6h161iWnE2cmbMTAWcDnywg/jQxiWo/HuZ8UrOTkn4VCtIO18WSAtHOIQKBgQDXVvKRQx8R7AS8viypGKqteR5JlWqap0Ia+uUowBGIwU+FVuLnzditVFjriWssAi5PJf6ZT56VnS6XKQWNHTXZIjBc3HJwBTUs6bghXdtWr+j5JfhBITDEWuw4ooyVpor+/yv9JUIKfn1yxXQqAAp7BVCYS7uohtiNlsYwRHfA3QKBgQC+fEXz603itcRZvmEyBGzNgeWWGIFRxDHCtWL8iFyWX2oxVz+OW9dFgZPdW1aHFC+RCaqg9EkB8QBa5ASiov0vdAefpLhru1uldlaDu+RIKKCNVGH3JYsHy7LHiyFyZ3StA7WiQm36EJAvKjVB+enpB+s6qiXmCwlf7ZM1KNcl4QKBgAHmMGl7kBCWZkxL2RT8tLSm9s9rU+9dPkYCpHbBiuYL3mmspH+q3xhYQBiDs8BFnKbyDNbJTvq+0iRfJj9iXJE3rfmDsDawtRFaVldk/oQ7NPDNluzsIAP7UU4GkPrY5yzsjzTCWVzCVNToTOf57B29pEJTmKoZ1lsZU1IlqHC5AoGBALTimiMI/csdxLlcGjw/C3sTsQsZdiRJZN97E+avLwz0yojUS1xKRmCQrfN0OvTG7GyUe12g3HtlemrVQLmYgUlAq8SjzSUwo9S6TWmHUT5cpinPScBB/IaIntryee6D474wWZkd8AWZGPJQ6IYgZkmN5Yit7pNHQ72+gx3mDHjBAoGASZvf+tPgw++Z3OSOzPBvVojYTwPPIQC7N3LC4h4yG3ayi6/KcYIx9+EQIY7e+GRzZsyDpa2IokpCetpXhbJLdZsZGCrdPczF3mqZHPZ+Kmx0WlKOkqx1FpHpfxgG0pZSSD2YuYOG2ZnR0IRxzyaavHlfyNnX2MC43vTyJtoc1AY=";

        String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAoDsQ/OsFTdnmP4O4Zp4IoOKv/pm+FXknGRx07kVgZcM5Vmn22MhnxEL/5hgPa09VzjCxNHDQI26RdUo2p3ZPN/GMeHi3rNl7LQ1Y1E1QSIVWUYv2T84Ag1YSA1WcRkEWrJHwtcWaeva7fbQ8tifIvTbBOQT7XhW3nLAODohicMUBGqS40LpjelDMndeEa0vceNmC3diwRILzK3Oihjaq8mUfJp7bt56Qfw1FFMiZjrJ8zSovVoAgaEEZtMmanoo7gIYf5e0j7O/Zxu3HQ4fHHNU/o49Ja6whz2CXmDUFC45YbvDEONEaQn4KBkYoBbuWDkkKa23EIua5iDXH/btzPQIDAQAB";

        String sign = CipherUtils.signByPrivateKey(plain, priKey);



        boolean ok = CipherUtils.verifyByPublicKey(plain, sign, pubKey);

        System.out.println("OK:"+ok);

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
        String plain = "{\"currency\":\"USDC\"}";

        System.out.println("plain 256:"+StringUtils.substring(plain, 0 ,256));
        //商户的私钥
        String priKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCeVobwaLcQwBTou+2LxsPigHOXR7YHpu+yQUbrmgZhlG7Qr5mYeYtmObl769i6nYQyjctabrS7YUX0xfdqWoo4K2lj3e4/OJ+PjD6lxY288EbjrCiZQ4nrIeL/EwLsMi7n93/WZ9LL5yZrYsN7vS9o279ij+hMbxajDV2ZKvftEmaNbCQAcJqKGauIB8qmDnf7AcJnSXnx+INDzMB4VXZVBBohLTguBd5EJulAFlrQWJEGrb7YocCOI3Ky2YXmVqOzAjFOBv0c/DF5QO+BVSOsKAeU0WtlXuwdFGbFjHLl8oAisIKg1p8EFF5PoZWXO1LX95gkgZXxiuNRnux5zL0PAgMBAAECggEAOfzjb3FSNiK6pZ+JuEqjm7TCYJGFQ1kqaMSKViezFZKYYPomjNZarKYQXad62KFudFtEscpgi01tIt9LpNoiy75uWwJAykuQ+C/7E5f9uEfhFmmK9tJq1L+01Ajg5aLdVdvpKBse8sklY2eowwz+q27rMQwWHcQDbNSsxjcb1Gj4hMhC8Qhq/DiNXacUNvKn2MbQVtJ5HhP5xh58TU8qHXcZAI+eguej9xa7p0jhCqBPUthFmV4MnRpqprjzEgh3NZM3XUgM4JCmX8DlrWI8Ce1QH+hAL7GYeBXwh7jd1FBRgJtTBIq5Wltz4tgABsAN7uvtEn6+hRM0wj5yyq7VEQKBgQDVye3gQ73rJeTvhHF6ILpx11OSTHFtjBdOzzrrvg24C5wNRH02ye17LZvwj75L3csq0ndR+3ck2XnY46AWZ79iYm/upMA/24TPLCjRwp3afnOf8UkKYaQpV3bH4b2/swWxK+41jmpCiqwlb6FBpxw0CeCHSJvTR2BxghqoJcglUQKBgQC9mc64n2ZleB/VXsg0xzwc7ZHxb3F9enVxSw9ltRuLUWCD2whyd2ITExnYYv0MGX7YlEOld4dOf40DYqjOiLkgtVV1olKwV+LQBfhtoV0znu5j1t/2Oie2WBfFlD17WuvD4JzmP3Ef7YZMNZTF+IlC1cVoMseETXL9u6o/hu+kXwKBgCetUVOU3vN8Ve/J8dGLr26fWuhE/awqGs1KkpHb9OnaZbzkoCSB92wr+8v6sYOdBy7MXs69T9Br+Dwziqt917wnrsRomTGAyTY16OF9MBSz8TuW6Upe8ruleur/z1p7nCvUjmIsKzZsTCSqghAQNqDF0IDrDdh5X8HRNqdMU8fxAoGBAIQJA1uwrbdF8y0850FR6bvfeX3f9PHEANtXwS479CWOEx9fvj8wghz0dVAqhzwQ2TPr9DvbxF9XFhVgdFv3/KwZe50C4ICrg2kIb1uxPt1+9VaTwb2P/C3QpSVTuYkY5Qywc7MoRRhN6fNScPt4u+XORr3sduLcqJKoSMQarPITAoGBALBom9cZuYuCaC8UQONwEb4j+Cfjj0sXt8V2S9kmnbu7WoN48+43BJXDDIes506iUWpRCvnGBM+e0I46vUnB0GX1I32zXQAfuUKg9ha9nlzogB5JLFoRo8I82iAxk35ibKjdXhNCzS1f70cs6fdaZIduopMaMB3XaAhR/EiYnQYA";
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
