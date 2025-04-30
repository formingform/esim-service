package com.topos.esim.common;


import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.util.io.pem.PemReader;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * ### Generate key
 * # BonusPay_key.pem                Key file name
 * # 2048                         Key size, at least 2048
 * openssl genrsa -out BonusPay_key.pem 2048
 *
 * ### Export public key
 * # BonusPay_key.pem               Key file generated in the previous step
 * # BonusPay_key_public.pem        Exported public key file name
 * openssl rsa -in BonusPay_key.pem -out BonusPay_key_public.pem -pubout
 *
 * ### Export Java-compatible private key
 * # BonusPay_key.pem               Key file generated in the first step
 * # BonusPay_key_Private.pem
 * openssl pkcs8 -in BonusPay_key.pem -topk8 -nocrypt -out BonusPay_key_private.pem
 */
@Slf4j
public class RSAUtils {

    private static final String SIGN_SHA256RSA_ALGORITHMS = "SHA256WithRSA";

    /**
     * 签名
     *
     * @param content
     * @param privateKey
     * @return
     * @throws Exception
     */
    public static String sign(String content, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance(SIGN_SHA256RSA_ALGORITHMS);
        signature.initSign(privateKey);
        signature.update(content.getBytes(StandardCharsets.UTF_8));
        // 签名使用Base64编码后得到的值即为请求数据中signature字段的值
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    /**
     * 验签
     *
     * @param content
     * @param signature
     * @param publicKey
     * @return
     */
    public static Boolean checkSign(String content, String signature, PublicKey publicKey) {
        try {
            log.info("content = {}", content);
            log.info("signature = {}", signature);
            Signature signatureTool = Signature.getInstance(SIGN_SHA256RSA_ALGORITHMS);
            signatureTool.initVerify(publicKey);
            signatureTool.update(content.getBytes(StandardCharsets.UTF_8));
            byte[] signbyte = Base64.getDecoder().decode(signature.getBytes());
            return signatureTool.verify(signbyte);
        } catch (Exception e) {
            log.error("signature error", e);
        }
        return false;
    }

    /**
     * 加载 pkcs8 格式私钥
     *
     * @param path
     * @return
     * @throws Exception
     */
    public static PrivateKey loadPrivateKey(String path) throws Exception {
        return loadPrivateKey(new FileInputStream(path));
    }

    public static PrivateKey loadPrivateKey(InputStream is) throws Exception {
        PemReader pemReader = new PemReader(new InputStreamReader(is));
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(pemReader.readPemObject().getContent());
        pemReader.close();
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(pkcs8EncodedKeySpec);
    }


    /**
     * 从X.509证书文件加载公钥
     *
     * @param path
     * @return
     * @throws Exception
     */
    public static PublicKey loadPublicKeyFromCerFile(String path) throws Exception {
        return loadPublicKeyFromCerFile(new FileInputStream(path));
    }

    public static PublicKey loadPublicKeyFromCerFile(InputStream is) throws Exception {
        CertificateFactory fact = CertificateFactory.getInstance("X.509");
        X509Certificate cer = (X509Certificate) fact.generateCertificate(is);
        return cer.getPublicKey();
    }

    /**
     * 从pem文件加载公钥
     *
     * @param path
     * @return
     * @throws Exception
     */
    public static PublicKey loadPublicKeyFromPemFile(String path) throws Exception {
        return loadPublicKeyFromPemFile(new FileInputStream(path));
    }

    public static PublicKey loadPublicKeyFromPemFile(InputStream is) throws Exception {
        PemReader pemReader = new PemReader(new InputStreamReader(is));
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(pemReader.readPemObject().getContent());
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }


//    public static void main(String[] args) throws Exception {
//        PrivateKey privateKey = RSAUtils.loadPrivateKey( FileUtils.getFileInputStream("D:\\gitlab.platon.network\\topos\\earn-service\\earn-api\\src\\main\\resources\\merchant_private_key.pem"));
//        PublicKey publicKey = RSAUtils.loadPublicKeyFromPemFile( FileUtils.getFileInputStream("D:\\gitlab.platon.network\\topos\\earn-service\\earn-api\\src\\main\\resources\\merchant_public_key.pem"));
//
//
//        String content = "hi,man...";
//        String signature = RSAUtils.sign(content, privateKey);
//        boolean rs = RSAUtils.checkSign(content, signature, publicKey);
//        System.out.println("content = " + content);
//        System.out.println("signature = " + signature);
//        System.out.println("rs = " + rs);
//    }
}
