package com.topos.esim.api.advice;

import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.topos.esim.api.request.ApiUser;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.MerchantKey;
import com.topos.esim.service.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.annotation.Resource;
import java.util.Objects;

@ControllerAdvice(basePackages = "com.topos")
@Slf4j
public class CustomResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    @Autowired
    private ObjectMapper objectMapper;

    @Resource
    private MerchantService merchantService;

    @Resource
    private SystemConfig systemConfig;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true; // 对所有响应生效
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        try {
            // 把响应体序列化为 JSON 字符串
            String jsonText = this.objectMapper.writeValueAsString(body);
            log.debug("请求路径：{} 响应JSON：{}",  request.getURI().getPath(), jsonText);

            //如果是商户的请求，响应头中需增加签名
            if ( returnType.hasMethodAnnotation(ApiUser.class)) {
                String target = Objects.requireNonNull(returnType.getMethodAnnotation(ApiUser.class)).target();
                if("merchant".equals(target)) {
                    String merchantId = request.getHeaders().getFirst("merchant-id");
                    MerchantKey merchantKey = merchantService.findMerchantKeyByMerchantId(merchantId);

                    String signBase64 = CipherUtils.signByPrivateKey(jsonText, CipherUtils.decryptByDES(merchantKey.getEsimPrivateKey(), systemConfig.getDesPassword()));
                    response.getHeaders().add("signature", signBase64);
                    response.getHeaders().add("merchaint-id", merchantId);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return body;
    }
}
