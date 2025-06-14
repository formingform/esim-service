package com.topos.esim.common;

import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @program: CSDN
 * @description: RSA工具类
 * @author: Alian
 * @create: 2021-06-08 09:30:14
 **/
public class CipherUtils {

    //签名算法名称
    private static final String RSA_KEY_ALGORITHM = "RSA";

    //标准签名算法名称
    private static final String RSA2_SIGNATURE_ALGORITHM = "SHA256withRSA";

    //RSA密钥长度,默认密钥长度是1024,密钥长度必须是64的倍数，在512到65536位之间,不管是RSA还是RSA2长度推荐使用2048
    private static final int KEY_SIZE = 2048;

    /**
     * 生成密钥对
     *
     * @return 返回包含公私钥的map
     */
    public static Map<String, String> generateKey() {
        KeyPairGenerator keygen;
        try {
            keygen = KeyPairGenerator.getInstance(RSA_KEY_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("RSA初始化密钥出现错误,算法异常");
        }

        //初始化密钥生成器
        keygen.initialize(KEY_SIZE, new SecureRandom());
        KeyPair keyPair = keygen.genKeyPair();
        //获取公钥并转成base64编码
        byte[] pub_key = keyPair.getPublic().getEncoded();
        String publicKeyStr = Base64.getEncoder().encodeToString(pub_key);
        //获取私钥并转成base64编码
        byte[] pri_key = keyPair.getPrivate().getEncoded();
        String privateKeyStr = Base64.getEncoder().encodeToString(pri_key);

        //创建一个Map返回结果
        Map<String, String> keyPairMap = new HashMap<>();
        keyPairMap.put("publicKeyStr", publicKeyStr);
        keyPairMap.put("privateKeyStr", privateKeyStr);


        System.out.println("publicKeyStr:" + publicKeyStr);
        System.out.println("privateKeyStr:" + privateKeyStr);

        return keyPairMap;
    }

    /**
     * 公钥加密(用于数据加密)
     *
     * @param data         加密前的字符串
     * @param publicKeyStr base64编码后的公钥
     * @return base64编码后的字符串
     * @throws Exception
     */
    public static String encryptByPublicKey(String data, String publicKeyStr) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyStr);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（加密模式）
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        //对数据加密
        byte[] encrypt = cipher.doFinal(data.getBytes());
        //返回base64编码后的字符串
        return Base64.getEncoder().encodeToString(encrypt);
    }

    /**
     * 私钥解密(用于数据解密)
     *
     * @param data          解密前的字符串
     * @param privateKeyBase64 私钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPrivateKey(String data, String privateKeyBase64) throws Exception {
        //Java原生base64解码
        byte[] priKey = Base64.getDecoder().decode(privateKeyBase64);
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用私钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * 公钥解密(用于数据验签)
     *
     * @param data         解密前的字符串
     * @param publicKeyBase64 base64编码后的公钥
     * @return 解密后的字符串
     * @throws Exception
     */
    public static String decryptByPublicKey(String data, String publicKeyBase64) throws Exception {
        //Java原生base64解码
        byte[] pubKey = Base64.getDecoder().decode(publicKeyBase64);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //根据转换的名称获取密码对象Cipher（转换的名称：算法/工作模式/填充模式）
        Cipher cipher = Cipher.getInstance(keyFactory.getAlgorithm());
        //用公钥初始化此Cipher对象（解密模式）
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        //对数据解密
        byte[] decrypt = cipher.doFinal(Base64.getDecoder().decode(data));
        //返回字符串
        return new String(decrypt);
    }

    /**
     * RSA签名
     *
     * @param data     待签名数据
     * @param priKey   私钥
     * @return 签名
     * @throws Exception
     */
    public static String signByPrivateKey(byte[] data, byte[] priKey) throws Exception {
        //创建PKCS8编码密钥规范
        PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //根据PKCS8编码密钥规范产生私钥对象
        PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(RSA2_SIGNATURE_ALGORITHM);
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

    /**
     * RSA校验数字签名
     *
     * @param data     待校验数据
     * @param sign     数字签名
     * @param pubKey   公钥
     * @return boolean 校验成功返回true，失败返回false
     */
    public static boolean verifyByPublicKey(byte[] data, byte[] sign, byte[] pubKey) throws Exception {
        //返回转换指定算法的KeyFactory对象
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_KEY_ALGORITHM);
        //创建X509编码密钥规范
        X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
        //根据X509编码密钥规范产生公钥对象
        PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
        //用指定算法产生签名对象Signature
        Signature signature = Signature.getInstance(RSA2_SIGNATURE_ALGORITHM);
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

    public static String encryptByDES(String plainText, String password) throws Exception {
         DESKeySpec desKeySpec = new DESKeySpec(password.getBytes(StandardCharsets.UTF_8));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey key = keyFactory.generateSecret(desKeySpec);

        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);

        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        String encryptedText = Base64.getEncoder().encodeToString(encryptedBytes);
        System.out.println("DES加密后的内容:" + encryptedText);
        return encryptedText;
    }

    public static String decryptByDES(String encryptedText, String password) throws Exception {
        DESKeySpec desKeySpec = new DESKeySpec(password.getBytes(StandardCharsets.UTF_8));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey key = keyFactory.generateSecret(desKeySpec);

        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);

        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedText));
        String plainText = new String(decryptedBytes, StandardCharsets.UTF_8);
        System.out.println("DES解密的内容:" + plainText);
        return plainText;
    }


    public static void mainW(String[] args) throws Exception {

        String planType = "";
        String countryCode = "";
        String dataSize = "0";
        String mcc = "";
        String throttledSpeed = "";



        String desc = "Total high speed data cap 5GB，network speed will be throttled into 128kbps  after high speed data used-up <br>*Hotspot sharing:support <br>*Coverage and Operator：<br>Malaysia-Celcom，Network-4G/5G，APN-cmhk；<br>Thailand-TrueMove H，Network-3G/4G/5G，APN-cmhk；<br>Singapore-SingTel，Network-3G/4G/5G，APN-cmhk；";


        String websiteDescription = desc;
        String websiteDescriptionUpperCase = websiteDescription.toUpperCase();

        boolean supportHotspotSharing = false;
        if(StringUtils.containsAnyIgnoreCase(websiteDescription, "Hotspot sharing:support")){
            supportHotspotSharing = true;
        }

        throttledSpeed = StringUtils.substringBetween(websiteDescription, "throttled into", "kbps").trim() + "kbps";

        System.out.println("throttledSpeed:" + throttledSpeed);

        System.out.println("supportHotspotSharing:" + supportHotspotSharing);


        String variantName = "CO Singapore Malaysia Thailand-3GB/Natural day+eSIM Carrier";
        System.out.println("productName:"+StringUtils.substringBefore(variantName, "-"));

        String currentCountryAlias = "SG,Singapore";
        String[] aliasList = currentCountryAlias.split(",");

        String eachCountryDesc = "";

        for(String alias : aliasList){
            int start  = websiteDescriptionUpperCase.indexOf(alias.toUpperCase()+"-");
            if(start > 0){
                int end = websiteDescriptionUpperCase.indexOf("；", start);

                if(end > start) {
                    //Taiwan (China)-Chunghwa，Network-4G/5G，APN-mobile.three.com.hk
                    eachCountryDesc = websiteDescription.substring(start, end);

                    String[] dataGroup = eachCountryDesc.split("，");
                    for (String data : dataGroup) {
                        String[] pair = data.split("-");
                        if (pair.length != 2) {
                            System.out.println("cannot parse origin product websiteDescription: " + websiteDescription);
                            continue;
                        }
                        if (pair[0].equalsIgnoreCase(alias)) {
                            String provider = pair[1];
                            System.out.println("provider:" + provider);
                        } else if (pair[0].equalsIgnoreCase("Network")) {
                            String network = pair[1];
                            System.out.println("network:" + network);
                        } else if (pair[0].equalsIgnoreCase("APN")) {
                            String apn = pair[1];
                            System.out.println("apn:" + apn);
                        }
                    }
                    break;
                }
            }
        }


        //Map<String, String> keyPairs = CipherUtils.generateKey();

/*
        String encoded = CipherUtils.signByPrivateKey("test", keyPairs.get("privateKeyStr"));

        System.out.println("encoded:" + encoded);

        boolean ok = CipherUtils.verifyByPublicKey("test", encoded, keyPairs.get("publicKeyStr"));

        System.out.println("ok:" + ok);
*/

        /*System.out.println("privateKeyBase64:" + keyPairs.get("privateKeyStr"));
        System.out.println("publicKeyBase64:" + keyPairs.get("publicKeyStr"));*/
/*        System.out.println("access key:" + CipherUtils.encryptByDES("7f1d2bfe-5a8d-4560-a639-a479b36b4102", "12345678"));

        System.out.println("access key:" + CipherUtils.encryptByDES("f4f27059-329a-47cb-ac5b-ddc485448e36", "12345678"));*/

    }
}
