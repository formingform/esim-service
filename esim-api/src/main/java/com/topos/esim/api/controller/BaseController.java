package com.topos.esim.api.controller;

import com.topos.esim.api.response.BaseResp;
import com.topos.esim.api.utils.ApiAuthorizationUtils;
import com.topos.esim.common.JUnitTestUtils;
import com.topos.esim.common.SpringUtils;
import com.topos.esim.dao.entity.AppConfig;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.dao.mapper.AppConfigMapper;
import com.topos.esim.service.EsimOrderService;
import com.topos.esim.service.EsimService;
import com.topos.esim.service.ProductService;

import javax.annotation.Resource;
import java.util.Map;

public abstract class BaseController {
    @Resource
    protected EsimService esimService;

    @Resource
    protected ProductService productService;

    @Resource
    protected AppConfigMapper appConfigMapper;

    @Resource
    protected EsimOrderService esimOrderService;

    protected <T> AppConfig validateHeaders(Map<String, String> headers, BaseResp<T> resp, String requestPlainText ){
        String apiKey =  headers.get("api-key");
        String nonce =  headers.get("nonce");
        String timestampStr =  headers.get("timestamp");
        String signature = headers.get("signature");

        if(apiKey==null || nonce==null || timestampStr==null || signature==null) {
            resp.setCode(-1);
            resp.setMsg("request header error");
            return null;
        }


        long timestamp = 0;
        try{
            timestamp = Long.parseLong(timestampStr);
        }catch (NumberFormatException e){
            resp.setCode(-1);
            resp.setMsg("request header error");
            return null;
        }

        EsimOrder esimOrder = esimService.findOrderByNonce(apiKey, nonce);
        if(esimOrder!=null) {
            resp.setCode(-1);
            resp.setMsg("request nonce exists");
            return null;
        }

        if(!JUnitTestUtils.isRunningTest() && !"dev".equalsIgnoreCase(SpringUtils.getActiveProfile())) {
            long currentTime = System.currentTimeMillis();
            long timeDiff = Math.abs(currentTime - timestamp);
            if (timeDiff > 5 * 60 * 1000) {
                resp.setCode(-1);
                resp.setMsg("request timeout");
                return null;
            }
        }

        AppConfig appConfig = appConfigMapper.selectByApiKey(apiKey);
        if(appConfig==null) {
            resp.setCode(-1);
            resp.setMsg("invalid api key");
            return null;
        }

        if(!JUnitTestUtils.isRunningTest() && !"dev".equalsIgnoreCase(SpringUtils.getActiveProfile())) {
            if (!ApiAuthorizationUtils.verifySignature(apiKey, appConfig.getApiSecret(), timestamp, nonce, requestPlainText==null?"":requestPlainText, signature)) {
                resp.setCode(-1);
                resp.setMsg("invalid signature");
                return null;
            }
        }

        return appConfig;

    }
}
