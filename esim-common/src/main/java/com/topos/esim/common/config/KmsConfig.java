package com.topos.esim.common.config;

import com.alibaba.fastjson2.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author Administrator
 */
@Slf4j
@Data
@Component
@ConfigurationProperties(prefix = "kms.config")
public class KmsConfig {

/*    private BigInteger gasPrice = BigInteger.valueOf(10000000000L);
    private BigInteger gasLimit = BigInteger.valueOf(1000000);*/
    private BigInteger transferLimit = BigInteger.valueOf(500000);

    public static final String CLASSPATH = "classpath:";



    /**
     * kms host
     */
    private String host = "http://10.2.8.108:8080";

    /**
     * 签名接口地址
     */
    private String signPath = "/api/v1/keys/{key_id}/sign";


    private String accessKeyId;
    private String accessKeySecret;



 /*   private List<KmsAccount> accountList;


    private Map<String, KmsAccount> kmsAccountMap;

    //名字和配置yml中一致
    public enum KmsAccountNames{
        system;
    }

    public  KmsAccount getKmsAccount(String kmsName){
        return kmsAccountMap.get(kmsName);
    }

    @Data
    public static class KmsAccount {
        private String name;
        private String keyId;
        private String address;
    }

    @PostConstruct
    public void init() throws Exception {
        log.info("KMS configuration information parsing starts...");
        try {
            kmsAccountMap = accountList.stream().collect(Collectors.toMap(KmsAccount::getName, kmsAccount -> kmsAccount));

        } catch (Exception e) {
            log.error("KMS configuration information parsing failed.", e);
            throw e;
        }
        log.info("KMS configuration information parsing ended...\n{}", JSON.toJSONString(kmsAccountMap));
    }*/

}
