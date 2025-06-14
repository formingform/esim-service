package com.topos.esim.api.controller;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import com.topos.esim.api.request.ApiUser;
import com.topos.esim.api.request.SyncData;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.api.response.SupplierDataSyncResponse;
import com.topos.esim.api.utils.ApiAuthorizationUtils;
import com.topos.esim.api.utils.OpenApiConverter;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.JUnitTestUtils;
import com.topos.esim.common.SpringUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.OriginProductService;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.openapi.response.SaleOrder;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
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
public class DataSyncController {

    @Resource
    private OriginProductService originProductService;

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private SupplierService supplierService;

    @Resource
    private OrderService orderService;


    @Operation(summary = "接受供应商的数据推送", description = "需要给供应商分配api-key/api-secret（并配置到供应商表），待签名数据：api-key + timestamp + nonce + action + data")
    @PostMapping("/sync")
    @ApiUser(target = "supplier")
    public SupplierDataSyncResponse sync(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody SyncData request) {
        BaseResp<String> resp = new BaseResp<>();

        log.debug("start sync, action: {}, data:{}", request.getAction(), request.getData());
        validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return SupplierDataSyncResponse.fail(resp.getMsg());
        }

        try {
            switch (request.getAction()){
                case PRODUCT_INFO:
                        handleProductInfo(request.getData());
                        break;
                case PRODUCT_PRICE:
                        handleProductPrice(request.getData());
                        break;
                case ORDER_STATUS:
                        handleOrderStatus(request.getData());
                        break;
                default :
                    return SupplierDataSyncResponse.fail("action not supported");
            }

        }catch(Exception e){
            log.error("/esim/sync error", e);
            return SupplierDataSyncResponse.fail(e.getMessage());
        }
        return SupplierDataSyncResponse.success();
    }


    private void handleProductInfo(String data){
        List<String> productTypeList = systemConfig.getSupplierProductType();

        List<OriginProduct> supportOriginProductList = new ArrayList<>();
        List<OriginProduct> tempOriginProductList = JSON.parseObject(data,  new TypeReference<List<OriginProduct>>(){}, JSONReader.Feature.SupportSmartMatch);
        for(OriginProduct originProduct : tempOriginProductList){
            if(productTypeList.contains(originProduct.getProductType().getType())){
                supportOriginProductList.add(originProduct);
            }

        }
        originProductService.save(supportOriginProductList);
    }

    private void handleProductPrice(String data){
        List<OriginVariantPrice> originVariantPriceList = JSON.parseObject(data,  new TypeReference<List<OriginVariantPrice>>(){}, JSONReader.Feature.SupportSmartMatch);
        originProductService.saveVariantPrice(originVariantPriceList);
        String a =

                "{\n" +
                        "    \"code\": 0,\n" +
                        "    \"msg\": \"\",\n" +
                        "    \"data\": {\n" +
                        "        \"total\": 2,\n" +
                        "        \"pageNo\": 1,\n" +
                        "        \"pageSize\": 20,\n" +
                        "        \"rows\": [\n" +
                        "            {\n" +
                        "                \"countryCode\": \"CN\",\n" +
                        "                \"countryName\": \"China\"\n" +
                        "            },\n" +
                        "            {\n" +
                        "                \"countryCode\": \"SG\",\n" +
                        "                \"countryName\": \"Singapore\"\n" +
                        "            }\n" +
                        "        ]\n" +
                        "    }\n" +
                        "}";
    }

    private void handleOrderStatus(String data){

        List<SaleOrder> saleOrderList = JSON.parseObject(data,  new TypeReference<List<SaleOrder>>(){}, JSONReader.Feature.SupportSmartMatch);

        Pair<List<Orders>, List<OrderQrcode>> pair =  OpenApiConverter.convertSaleOrder(saleOrderList);
        List<Orders> updateOrderList = pair.getLeft();
        List<OrderQrcode> orderQrcodeList = pair.getRight();
        orderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
    }


    private <T> void validateHeaders(Map<String, String> headers, BaseResp<T> resp, String requestPlainText ){
        String apiKey =  headers.get("api-key");
        String nonce =  headers.get("nonce");
        String timestampStr =  headers.get("timestamp");
        String signature = headers.get("signature");

        if(apiKey==null || nonce==null || timestampStr==null || signature==null) {
            resp.setCode(-1);
            resp.setMsg("request header error");
            return;
        }


        long timestamp = 0;
        try{
            timestamp = Long.parseLong(timestampStr);
        }catch (NumberFormatException e){
            resp.setCode(-1);
            resp.setMsg("request header error");
            return ;
        }

        if (!ApiAuthorizationUtils.isTimestampValid(timestamp)) {
            resp.setCode(-1);
            resp.setMsg("timestamp timeout");
            return ;
        }

        Supplier supplier = supplierService.findSupplierByCallbackAccessId(apiKey);
        if(supplier==null) {
            resp.setCode(-1);
            resp.setMsg("invalid api-key");
            return ;
        }


        String callbackAccessKey = supplier.getCallbackAccessKey();
        try {
            CipherUtils.decryptByDES(callbackAccessKey, systemConfig.getDesPasswordForRsaPrivateKey());
        } catch (Exception e) {
            log.error("DES decrypt supplier's callback access key error", e);
        }


        //if(!JUnitTestUtils.isRunningTest() && !"dev".equalsIgnoreCase(SpringUtils.getActiveProfile())) {
            if (!ApiAuthorizationUtils.verifyHmac256(apiKey, callbackAccessKey, timestamp, nonce, requestPlainText==null?"":requestPlainText, signature)) {
                resp.setCode(-1);
                resp.setMsg("invalid signature");
                return ;
            }
        //}
    }
}
