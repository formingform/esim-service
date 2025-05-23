package com.topos.esim.api.controller;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import com.topos.esim.api.request.SyncData;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.api.response.SyncResponse;
import com.topos.esim.api.utils.OpenApiConverter;
import com.topos.esim.common.SysConfig;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.dao.entity.Product;
import com.topos.esim.dao.entity.ProductPrice;
import com.topos.esim.service.ProductService;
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
public class DataSyncController extends BaseController {

    @Resource
    private ProductService productService;

    @Resource
    private SysConfig sysConfig;


    @Operation(summary = "接受第三方的数据推送", description = "需要给第三方分配并在yml中配置api-key/api-secret, 待签名数据：api-key + timestamp + nonce + action + data")
    @PostMapping("/sync")
    public SyncResponse sync(@ApiIgnore @RequestHeader Map<String, String> headers, @Validated @RequestBody SyncData request) {
        BaseResp<String> resp = new BaseResp<>();

        log.debug("receive push-data, action: {}, data:{}", request.getAction(), request.getData());


        validateHeaders(headers, resp, request.getPlainText());
        if(resp.getCode()!=0){
            return SyncResponse.fail(resp.getMsg());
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
                    return SyncResponse.fail("action not supported");
            }

        }catch(Exception e){
            log.error("/esim/sync error", e);
            return SyncResponse.fail(e.getMessage());
        }
        return SyncResponse.success();
    }


    private void handleProductInfo(String data){
        List<String> productTypeList = sysConfig.getSupportEsimProductType();
        List<Product> supportProductList = new ArrayList<>();
        List<Product> tempProductList = JSON.parseObject(data,  new TypeReference<List<Product>>(){}, JSONReader.Feature.SupportSmartMatch);
        for(Product product:tempProductList){
            if(productTypeList.contains(product.getProductType().getType())){
                supportProductList.add(product);
            }

        }
        productService.save(supportProductList);
    }

    private void handleProductPrice(String data){
        List<ProductPrice> productPriceList = JSON.parseObject(data,  new TypeReference<List<ProductPrice>>(){}, JSONReader.Feature.SupportSmartMatch);
        productService.saveVariantPrice(productPriceList);
    }

    private void handleOrderStatus(String data){

        List<SaleOrder> saleOrderList = JSON.parseObject(data,  new TypeReference<List<SaleOrder>>(){}, JSONReader.Feature.SupportSmartMatch);

        Pair<List<EsimOrder>, List<OrderQrcode>> pair =  OpenApiConverter.convertSaleOrder(saleOrderList);
        List<EsimOrder> updateOrderList = pair.getLeft();
        List<OrderQrcode> orderQrcodeList = pair.getRight();
        /*
        List<EsimOrder> updateOrderList = new ArrayList<EsimOrder>();
        List<OrderQrcode> orderQrcodeList = new ArrayList<OrderQrcode>();

        for(com.topos.esim.service.openapi.response.SaleOrder saleOrder : saleOrderList){
            if(saleOrder!=null && saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
                if (saleOrder.getOrder_lines().get(0) != null){
                    if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) ) { //成功
                        EsimOrder esimOrder = new EsimOrder();
                        esimOrder.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        esimOrder.setStatus(EsimOrder.Status.RECHARGE_SUCCESS);
                        updateOrderList.add(esimOrder);

                        if(saleOrder.getOrder_lines().get(0).getData()!=null && !saleOrder.getOrder_lines().get(0).getData().isEmpty()) {
                            orderQrcodeList.add(this.getOrderQrcode(esimOrder.getId(), saleOrder.getOrder_lines().get(0).getData().get(0)));
                        }

                    } else if ("cancel".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //充值失败
                        EsimOrder esimOrder = new EsimOrder();
                        esimOrder.setId(Long.parseLong(saleOrder.getCustomer_order_ref()));
                        esimOrder.setStatus(EsimOrder.Status.RECHARGE_FAIL);
                        updateOrderList.add(esimOrder);
                    }
                }
            }
        }*/
        esimOrderService.batchUpdate4rechargeResult(updateOrderList, orderQrcodeList);
    }

   /* private OrderQrcode getOrderQrcode(long esimOrderId, Map<String, String> data) {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setEsimOrderId(esimOrderId);
        qrcode.setUid(data.get("uid"));
        qrcode.setApn(data.get("apn"));
        qrcode.setPuk(data.get("puk"));
        qrcode.setPin(data.get("pin"));
        qrcode.setPlanId(data.get("plan_id"));
        qrcode.setQrcodeContent(data.get("qrCodeContent"));
        qrcode.setValidTime(data.get("validTime"));
        qrcode.setStatus(data.get("state"));

        return qrcode;
    }*/
}
