package com.topos.esim.api.controller;


import com.alibaba.fastjson2.JSON;
import com.topos.esim.api.request.CreateOrderRequest;
import com.topos.esim.api.request.GetBalanceRequest;
import com.topos.esim.api.request.GetOrderResultRequest;
import com.topos.esim.api.request.GetProductRequest;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.common.SysConfig;
import com.topos.esim.common.pojo.OrderResult;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.OrderQrcodeMapper;
import com.topos.esim.service.Converter;
import com.topos.esim.service.config.RestTemplateConfiguration;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/esim")
@Slf4j
public class EsimController extends BaseController {


    @Resource
    private OrderQrcodeMapper orderQrcodeMapper;

    @Resource
    private SysConfig sysConfig;


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @return
     */
    @Operation(summary = "获取支持的国家", description = "只需列出目前上架商品的支持的国家。<br/>待签名数据：api-key + timestamp + nonce")
    @PostMapping("/listCountry")
    public BaseResp<List<Country>> listCountry(@ApiIgnore @RequestHeader Map<String, String> headers, @RequestBody String reqJson) {
        log.debug("start listCountry");
        BaseResp<List<Country>> resp = new BaseResp<>();

        validateHeaders(headers, resp, "");
        if(resp.getCode()!=0){
            return resp;
        }

        try{
            resp.setData(esimService.listCountry());
        }catch (Throwable e){
            log.error("getCountry error", e);
            resp.setCode(-1);
            resp.setMsg(e.getMessage());
        }
        log.debug("getCountry resp:{}", JSON.toJSONString(resp, RestTemplateConfiguration.filter));
        return resp;
    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "获取某个国家支持的产品信息", description = "每个产品还包含产品变体，用户下单的是产品变体。<br/>项目启动时，如果Product表是空的，则会从openAPI获取全量产品和变体数据，作为系统初始化数据。<br/>如果输入的国家ISO代码为空，则查询所有的产品。<br/>待签名数据：api-key + timestamp + nonce + country_iso")
    @PostMapping("/getProduct")
    public BaseResp<List<OriginProduct>> getProduct(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetProductRequest request) {
        log.debug("start getProduct");

        BaseResp<List<OriginProduct>> resp = new BaseResp<>();
        if(request==null){
            request = new GetProductRequest();
        }
        validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return resp;
        }

        try {
            List<OriginProduct> originProductList = originProductService.listProductByCountryIso(request.getCountry_iso());
            resp.setData(originProductList);
        }catch (Throwable e) {
            log.error("getProduct error", e);
            resp.setCode(-1);
            resp.setMsg(e.getMessage());
        }
        log.debug("getProduct resp:{}", JSON.toJSONString(resp, RestTemplateConfiguration.filter));
        return resp;
    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "充值下单", description = "提交一个充值请求，成功的话将得到一个订单编号。<br/> 待签名数据：api-key + timestamp + nonce + country_iso + beneficial_account + variantCode1 + quantity1 + variantCode2 + quantity2... + receiveAuthorization")
    @PostMapping("/order/create")
    public BaseResp<Long> create(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody CreateOrderRequest request) {

        log.debug("start orderCreate:{}", JSON.toJSONString(request));

        //- //下单接口中增加一个币种参数，USDT/USDC
        //
        //  //解析代码中先做from余额是否足够，以及授权金额是否和price一致。
        //
        BaseResp<Long> resp = new BaseResp<>();

        AppConfig appConfig = validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return resp;
        }

        try{
            resp.setData(esimService.createOrder(request.getCountry_iso(), request.getBeneficial_account(), request.getVariant_list().get(0), request.getReceive_authorization(), headers, appConfig));
        }catch(Throwable e){
            log.error("create order error", e);
            resp.setCode(-1);
            resp.setMsg(e.getMessage());
        }
        log.debug("orderCreate resp:{}", JSON.toJSONString(resp, RestTemplateConfiguration.filter));
        return resp;
    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "查询充值订单的结果", description = "查询充值订单的结果,可以支持输入多个订单号<br/> 待签名数据：api-key + timestamp + nonce + order_id1,order_id2,order_id3....")
    @PostMapping("/order/getResult")
    public BaseResp<List<OrderResult>> getResult(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetOrderResultRequest request) {

        log.debug("start getOrderResult:{}", JSON.toJSONString(request));

        BaseResp<List<OrderResult>> resp = new BaseResp<>();

        validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return resp;
        }


        try {
            List<Orders> ordersList = orderService.listOrder(request.getOrder_id());
            if (ordersList == null || ordersList.isEmpty()) {
                resp.setCode(-1);
                resp.setMsg("not found");
            } else {

                List<OrderResult> resultList = new ArrayList<>();

                for (Orders orders : ordersList) {
                    OrderResult orderResult = Converter.convert2OrderResult(orders);

                    //只有完全成功后，才展示二维码给用户
                    if(orders.getStatus()== Orders.Status.COMPLETED){
                        OrderQrcode orderQrcode = orderQrcodeMapper.selectByPrimaryKey(orders.getId());

                        if(orderQrcode!=null){
                            orderResult.setQrcodeContent(orderQrcode.getQrcodeContent());
                        }
                    }
                    resultList.add(orderResult);

                }

                resp.setData(resultList);
            }
        }catch(Throwable e){
            log.error("getResult error", e);
            resp.setCode(-1);
            resp.setMsg(e.getMessage());
        }
        log.debug("getOrderResult resp:{}", JSON.toJSONString(resp, RestTemplateConfiguration.filter));
        return resp;
    }


    /**
     *
     * @param headers 需要加上 @ApiIgnore 声明，这样就不会在DOC文档中展示headers这个参数了。然后在com.topos.esim.api.config.Swagger3Config中，配置每个请求的header需要的参数
     * @param request
     * @return
     */
    @Operation(summary = "查询PlatON链上的USDT资产余额", description = "查询PlatON链上的USDT资产余额。<br/> 待签名数据：api-key + timestamp + nonce + address")
    @PostMapping("/getUSDTBalance")
    public BaseResp<String> getUSDTBalance(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody GetBalanceRequest request) {

        log.debug("start getUSDTBalance:{}", JSON.toJSONString(request));

        BaseResp<String> resp = new BaseResp<>();

        validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return resp;
        }

        try {
            String balance = esimService.getUSDTBalance(request.getAddress());
            resp.setData(balance);
        }catch(Throwable e){
            log.error("getUSDTBalance error", e);
            resp.setCode(-1);
            resp.setMsg(e.getMessage());
        }
        log.debug("getUSDTBalance resp:{}", JSON.toJSONString(resp, RestTemplateConfiguration.filter));
        return resp;
    }



/*
    private <T> AppConfig validateHeaders(Map<String, String> headers, BaseResp<T> resp, String requestPlainText ){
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

    }*/
}
