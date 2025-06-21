package com.topos.esim.service.openapi;


import cn.hutool.core.text.UnicodeUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.common.exception.SubmitFailedCauseOderIdExist;
import com.topos.esim.dao.entity.OriginProduct;
import com.topos.esim.dao.entity.OriginVariantPrice;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.openapi.request.*;
import com.topos.esim.service.openapi.response.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class OpenApiService {
    @Resource
    private RestTemplate restTemplate;


    @Resource
    private SupplierService supplierService;
    @Autowired
    private SystemConfig systemConfig;


    private HttpHeaders buildHttpHeaders(Object request, String accessId, String accessKey) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_JSON);

        //String json = JSON.toJSONString(request, filter);

        try {
            accessKey = CipherUtils.decryptByDES(accessKey, systemConfig.getDesPassword());
        }catch (Exception e){
            log.error("DES decrypt supplier's access key error", e);
        }
        String json = JSON.toJSONString(request);
        String plain = accessKey + UnicodeUtil.toUnicode(json, true) + accessId;
        plain  = plain.replaceAll(" ", "");

        System.out.println("plain:" + plain);

        byte[] utf8Bytes = plain.getBytes(StandardCharsets.UTF_8);

        String digest = Hex.encodeHexString(DigestUtils.md5Digest(utf8Bytes));

        System.out.println("digest:" + digest);

        headers.add("Content-Type", "application/json");
        headers.add("X-Channel-Id", accessId);
        headers.add("X-Channel-Language", "en_US");
        headers.add("X-sign-Method", "md5");
        headers.add("X-Sign-Value", digest);

        return headers;
    }




    public List<OriginProduct> getProductList(String productType, int start, int length) {
        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());
        String url = supplier.getAccessUrl() + "get_proudct_list";


        GetOriginProductRequest request = new GetOriginProductRequest();
        request.setProduct_type(productType);
        request.setStart(start);
        request.setLength(length);

        HttpEntity<GetOriginProductRequest> httpEntity = new HttpEntity<GetOriginProductRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        log.debug("getProductList url:{}", url);
        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug("getProductList response: {}", response);
        RedundantResponse redundantCommonResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);

        assert redundantCommonResponse != null;
        if("ok".equalsIgnoreCase(redundantCommonResponse.getStatus())){
            log.debug("getProductList result: {}", redundantCommonResponse.getResult());
            DataResponse<List<OriginProduct>> commonResponse = JSON.parseObject(redundantCommonResponse.getResult(), new TypeReference<DataResponse<List<OriginProduct>>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert commonResponse != null;
            if("ok".equalsIgnoreCase(commonResponse.getStatus())){
                return  commonResponse.getData();
            }else{
                throw new BizException(commonResponse.getMessage());
            }
        }else{
            throw new BizException(redundantCommonResponse.getResult());
        }
    }

    public List<OriginVariantPrice> getProductPrice(String productCode) {
        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());
        String url = supplier.getAccessUrl() + "get_proudct_price";

        GetOriginVariantPriceRequest request = new GetOriginVariantPriceRequest();
        request.setProduct_code(productCode);
        request.setStart(1);
        request.setLength(50);

        HttpEntity<GetOriginVariantPriceRequest> httpEntity = new HttpEntity<GetOriginVariantPriceRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug("getProductPrice response: {}", response);

        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);

        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<List<OriginVariantPrice>> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<List<OriginVariantPrice>>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                return  dataResponse.getData();
            }else{
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }

    public CreatePurchaseOrderResponse createPurchaseOrder(CreateEsimOrderRequest request) {
        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());
        String url = supplier.getAccessUrl() + "create_purchase_order";

        //HttpEntity<String> httpEntity = new HttpEntity<String>(JSON.toJSONString(request, filter), buildHttpHeaders(request, accessId, accessKey));
        HttpEntity<CreateEsimOrderRequest> httpEntity = new HttpEntity<CreateEsimOrderRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));
        log.debug("createPurchaseOrder request: {}", JSON.toJSONString(request));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug("createPurchaseOrder response: {}", response);

        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);

        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<CreatePurchaseOrderResponse> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<CreatePurchaseOrderResponse>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                return  dataResponse.getData();
            }else{
                if(dataResponse.getMessage().indexOf("客户订单编号的订单已经存在")>0){
                    throw new SubmitFailedCauseOderIdExist();
                }
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }


    public List<com.topos.esim.service.openapi.response.SaleOrder> getSaleOrderStatus(GetSaleOrderStatusRequest request) {

        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());

        String url = supplier.getAccessUrl() + "get_sale_order_status";

        HttpEntity<GetSaleOrderStatusRequest> httpEntity = new HttpEntity<GetSaleOrderStatusRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug("getSaleOrderStatus response: {}", response);

        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);
        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<List<com.topos.esim.service.openapi.response.SaleOrder>> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<List<com.topos.esim.service.openapi.response.SaleOrder>>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                return  dataResponse.getData();
            }else{
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }

    public List<SaleOrderEsimQrcode> getSaleOrderEsimQrcode(GetSaleOrderEsimQrcodeRequest request) {
        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());
        String url = supplier.getAccessUrl() + "get_sale_order_esim_qrcode";

        HttpEntity<GetSaleOrderEsimQrcodeRequest> httpEntity = new HttpEntity<GetSaleOrderEsimQrcodeRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

        log.debug("getSaleOrderEsimQrcode response: {}", response);
        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);
        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<List<SaleOrderEsimQrcode>> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<List<SaleOrderEsimQrcode>>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                return  dataResponse.getData();
            }else{
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }


    /**
     * 查询套餐状态，
     * @param request
     * @return
     */
    public DataPlanStatus getDataPlanStatus(GetDataPlanStatusRequest request) {
        Supplier supplier = supplierService.checkBySupplierId(systemConfig.getSupplierId());
        String url = supplier.getAccessUrl() + "get_data_plan_status";

        HttpEntity<GetDataPlanStatusRequest> httpEntity = new HttpEntity<GetDataPlanStatusRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

        log.debug("getDataPlanStatus response: {}", response);
        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);
        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<DataPlanStatus> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<DataPlanStatus>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                return  dataResponse.getData();
            }else{
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }



}









