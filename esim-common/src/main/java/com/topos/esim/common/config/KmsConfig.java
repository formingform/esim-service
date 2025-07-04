package com.topos.esim.common.config;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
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

    @Resource
    private SystemConfig systemConfig;


}
