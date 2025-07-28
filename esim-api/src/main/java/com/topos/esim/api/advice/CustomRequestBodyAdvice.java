package com.topos.esim.api.advice;

import com.topos.esim.api.request.ApiUser;
import com.topos.esim.api.utils.ApiAuthorizationUtils;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.common.exception.MerchantDisabled;
import com.topos.esim.common.exception.MerchantNotFound;
import com.topos.esim.dao.entity.Merchant;
import com.topos.esim.dao.entity.MerchantKey;
import com.topos.esim.service.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Objects;

@RestControllerAdvice
@Slf4j
public class CustomRequestBodyAdvice extends RequestBodyAdviceAdapter {


    @Resource
    private MerchantService merchantService;
    @Autowired
    private SystemConfig systemConfig;


    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    private void validateHeaders(String merchantId, String timestampStr,  String signature, String requestJson) {
        if(StringUtils.isAllEmpty(merchantId, timestampStr,signature)){
            throw new BizException(-1, "invalid http header");
        }
        long timestamp = 0;
        try{
            timestamp = Long.parseLong(timestampStr);
        }catch (NumberFormatException e){
            throw new BizException(-1, "invalid timestamp");

        }

        ApiAuthorizationUtils.checkHeaderTimestamp(timestamp,systemConfig.getTimestampDiffSeconds());

        Merchant merchant = merchantService.findMerchantByMerchantId(merchantId);
        if(merchant == null){
            log.error("merchant not found, merchantId:{}", merchantId);
            throw new MerchantNotFound();
        }else if(!merchant.getEnable()){
            log.error("merchant is disabled, merchantId:{}", merchantId);
            throw new MerchantDisabled();
        }

        MerchantKey merchantKey = merchantService.findMerchantKeyByMerchantId(merchantId);
        if(merchantKey==null) {
            throw new BizException(-1, "merchant public key not configured");
        }

        try {

            if (!CipherUtils.verifyByPublicKey(requestJson, signature, merchantKey.getMerchantPublicKey())) {
                log.debug("header signature: {}", signature);
                log.debug("public key: {}", merchantKey.getMerchantPublicKey());
                throw new BizException(-1, "invalid signature");
            }

        } catch (Exception e){
            throw new BizException(-1, "invalid signature");
        }
    }
    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
        byte[] payload = org.springframework.util.StreamUtils.copyToByteArray(inputMessage.getBody());
        log.debug("收到请求：{}， JSON：{}", parameter.getMethodAnnotation(PostMapping.class).value()[0], new String(payload));


        //如果是商户的请求，则需要验签请求头中签名

        if ( parameter.hasMethodAnnotation(ApiUser.class)) {
            String target = Objects.requireNonNull(parameter.getMethodAnnotation(ApiUser.class)).target();
            if("merchant".equals(target)){
                String merchantId = inputMessage.getHeaders().getFirst("merchant-id");
                String timestampStr =  inputMessage.getHeaders().getFirst("timestamp");
                String signature = inputMessage.getHeaders().getFirst("signature");

                validateHeaders(merchantId, timestampStr, signature,  new String(payload));
            }
        }

        return new HttpInputMessage() {
            @Override
            public HttpHeaders getHeaders() {
                return inputMessage.getHeaders();
            }
            @Override
            public InputStream getBody() throws IOException {
                // 使用原始数据构建为 ByteArrayInputStream
                return new ByteArrayInputStream(payload);
            }
        };

    }
}
