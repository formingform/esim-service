package com.topos.esim.service.kms;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.EthersUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.dao.entity.KmsAccount;
import com.topos.esim.service.KmsAccountService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Hash;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class KmsService {

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private KmsConfig kmsConfig;


    public KmsResponse signRequest(String keyId, String data) {
        Map<String, Object> body = new HashMap<>(2);
        body.put("data", data);
        body.put("data_encoding", "HEX");

        log.info("Send signature request to kms, request parameter: {}.", JSON.toJSONString(body));

        KmsResponse kmsResult = new KmsResponse();

        try {
            String signPath = kmsConfig.getSignPath().replace("{key_id}", keyId);
            String url = kmsConfig.getHost() + signPath;

            Map<String, String> header = this.getHeader(body);

            log.info("request URL: {}.", url);

            log.info("request header: {}.", JSON.toJSONString(header));

            String response = this.postRequest(url, header, body);
            log.info("Kms returns the signature result: {}.", response);

            KmsSignResponse kmsSignResponse = JSON.parseObject(response, KmsSignResponse.class);
            if (null != kmsSignResponse.getCode()) {
                log.error("Kms signed request returned error, error code: {}, error message: {}.",  kmsSignResponse.getCode(), kmsSignResponse.getMessage());
                kmsResult.setStatus(KmsResponse.Status.FAILED);
                kmsResult.setErrMsg(kmsSignResponse.getMessage());
            } else {
                if (StringUtils.isEmpty(kmsSignResponse.getSignature())) {
                    log.error("Kms signature return result is empty.");

                    kmsResult.setStatus(KmsResponse.Status.FAILED);
                    kmsResult.setErrMsg("Kms signature return result is empty.");
                } else {
                    kmsResult.setStatus(KmsResponse.Status.SUCCESS);
                    kmsResult.setSignature(kmsSignResponse.getSignature());

                    log.info("recovered address from KMS signature: {}.", EthersUtils.recoverAddress(data, kmsSignResponse.getSignature()));
                }
            }
        } catch (Exception e) {
            log.error("Kms signature request exception.", e);

            kmsResult.setStatus(KmsResponse.Status.EXCEPTION);
            kmsResult.setErrMsg(e.getMessage());
        }

        return kmsResult;
    }


    protected String postRequest(String url, Map<String, String> header, Map<String, Object> body) {
        return HttpUtil.createPost(url).headerMap(header, true).setConnectionTimeout(10000).setReadTimeout(30000)
                .body(JSON.toJSONString(body)).execute().body();
    }

    protected String getRequest(String url, Map<String, String> header) {
        return HttpUtil.createGet(url).headerMap(header, true).execute().charset(StandardCharsets.UTF_8).body();
    }

    public static String convertGmtTime(Date date) {
        DateFormat df = new SimpleDateFormat("E, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH);
        df.setTimeZone(TimeZone.getTimeZone("GMT"));
        return df.format(date);
    }

    protected Map<String, String> getHeader(Map<String, Object> body) throws Exception {
        String date = convertGmtTime(new Date());
        String authorization = this.getAuthorization(body, date);
        Map<String, String> header = new HashMap<>(3);
        header.put("Content-Type", "application/json");
        header.put("Authorization", authorization);
        header.put("Date", date);
        return header;
    }

    protected String getAuthorization(Map<String, Object> body, String date) throws Exception {
        String bodyJson = JSON.toJSONString(body);
        StringBuilder signData = new StringBuilder();
        signData.append("POST\n");
        if (!body.isEmpty()) {
            byte[] sha256 = Hash.sha256(bodyJson.getBytes());
            byte[] base64 = Base64.getEncoder().encode(sha256);
            signData.append(new String(base64));
        }
        signData.append("\napplication/json\n").append(date);

        return getSign(signData.toString());
    }

    protected String getSign(String signData) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        String encryptAccessKeySecret = kmsConfig.getAccessKeySecret();

        String accessKeySecret= CipherUtils.decryptByDES(encryptAccessKeySecret, systemConfig.getDesPassword());

        String accessKeyId = kmsConfig.getAccessKeyId();
        SecretKeySpec secretKeySpec = new SecretKeySpec(accessKeySecret.getBytes(), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hmacSha256 = mac.doFinal(signData.getBytes());
        String signature = Base64.getEncoder().encodeToString(hmacSha256);
        return "MPC-KMS " + accessKeyId + ":" + signature;
    }


    @Data
    public class KmsSignResponse {
        /**
         * 错误码
         */
        private Integer code;

        /**
         * 错误信息
         */
        private String message;

        /**
         * 任务id
         */
        private String taskId;

        /**
         * 签名结果
         */
        private String signature;
    }


}
