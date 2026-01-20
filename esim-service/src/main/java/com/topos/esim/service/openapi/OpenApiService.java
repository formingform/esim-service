package com.topos.esim.service.openapi;


import cn.hutool.core.text.UnicodeUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import com.topos.esim.common.*;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.common.exception.SupplierCreateOrderFailed;
import com.topos.esim.common.exception.SupplierOrderExist;
import com.topos.esim.dao.entity.OriginProduct;
import com.topos.esim.dao.entity.OriginVariantPrice;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.openapi.request.*;
import com.topos.esim.service.openapi.response.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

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

        try {
            accessKey = CipherUtils.decryptByDES(accessKey, systemConfig.getDesPassword());
        }catch (Exception e){
            log.error("DES decrypt supplier's access key error", e);
        }
        String data = "";
        if(request instanceof String){
            data = (String) request;
        }else{
            data = JSON.toJSONString(request);
        }

        String plain = accessKey + UnicodeUtil.toUnicode(data, true) + accessId;
        plain  = plain.replaceAll(" ", "");

        //System.out.println("plain:" + plain);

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



    private HttpHeaders buildHttpHeaders(Object request, String accessId, String accessKey, MediaType mediaType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(mediaType));
        headers.setContentType(mediaType);

        try {
            accessKey = CipherUtils.decryptByDES(accessKey, systemConfig.getDesPassword());
        }catch (Exception e){
            log.error("DES decrypt supplier's access key error", e);
        }
        String data = "";
        if(request instanceof String){
            data = (String) request;
        }else{
            data = JSON.toJSONString(request);
        }

        String plain = accessKey + UnicodeUtil.toUnicode(data, true) + accessId;
        plain  = plain.replaceAll(" ", "");

        //System.out.println("plain:" + plain);

        byte[] utf8Bytes = plain.getBytes(StandardCharsets.UTF_8);

        String digest = Hex.encodeHexString(DigestUtils.md5Digest(utf8Bytes));

        //System.out.println("digest:" + digest);

        headers.add("Content-Type", mediaType.getType());
        headers.add("X-Channel-Id", accessId);
        headers.add("X-Channel-Language", "en_US");
        headers.add("X-sign-Method", "md5");
        headers.add("X-Sign-Value", digest);

        return headers;
    }


    public List<OriginProduct> getProductList(Supplier supplier, String productType, int start, int length) {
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

            if(JUnitTestUtils.isRunningTest()) {
                String fileName = "./logs/originProduct_" + supplier.getSupplierName() + "_" + DateFormatUtils.format(new Date(), "yyyyMMdd") + ".json";
                try {
                    FileUtils.writeStringToFile(new File(fileName), redundantCommonResponse.getResult(), StandardCharsets.UTF_8);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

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

    public BigDecimal getProductPrice(String productCode) {
        Supplier supplier = supplierService.checkCurrentSupplier();

        String url = supplier.getAccessUrl() + "get_proudct_price";

        GetOriginVariantPriceRequest request = new GetOriginVariantPriceRequest();

        request.setProduct_code( Arrays.asList(productCode));
        request.setStart(0);
        request.setLength(1);
        //log.debug("getProductPrice request: {}", JsonUtils.toJSONString(request));

        HttpEntity<GetOriginVariantPriceRequest> httpEntity = new HttpEntity<GetOriginVariantPriceRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug("getProductPrice response: {}", response);

        RedundantResponse redundantResponse = JSON.parseObject(response.getBody(), RedundantResponse.class, JSONReader.Feature.SupportSmartMatch);

        assert redundantResponse != null;
        if("ok".equalsIgnoreCase(redundantResponse.getStatus())){
            DataResponse<List<OriginVariantPrice>> dataResponse = JSON.parseObject(redundantResponse.getResult(), new TypeReference<DataResponse<List<OriginVariantPrice>>>(){}, JSONReader.Feature.SupportSmartMatch);
            assert dataResponse != null;
            if("ok".equalsIgnoreCase(dataResponse.getStatus())){
                if(dataResponse.getData().size()==1){//因为默认只查询一个产品
                    return dataResponse.getData().get(0).getPrice();
                }else{
                    throw new BizException("产品价格没有查询到");
                }

            }else{
                throw new BizException(dataResponse.getMessage());
            }
        }else{
            throw new BizException(redundantResponse.getResult());
        }
    }

    public CreatePurchaseOrderResponse createPurchaseOrder(CreateEsimOrderRequest request) {
        if(systemConfig.isMockSupplier()){
            return mockCreatePurchaseOrder(request);
        }

        Supplier supplier = supplierService.checkCurrentSupplier();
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
                return dataResponse.getData();
            }else if(StringUtils.contains(dataResponse.getMessage(),"duplicated") || StringUtils.contains(dataResponse.getMessage(), "订单已经存在")){
                throw new SupplierOrderExist();
            }else{
                throw new SupplierCreateOrderFailed(dataResponse.getMessage());
            }
        }else{
            throw new SupplierCreateOrderFailed(redundantResponse.getResult());
        }
    }

    public CreatePurchaseOrderResponse mockCreatePurchaseOrder(CreateEsimOrderRequest request) {
        CreatePurchaseOrderResponse  createPurchaseOrderResponse = new CreatePurchaseOrderResponse();
        createPurchaseOrderResponse.setCustomer_order_ref(request.getCustomer_order_ref());
        createPurchaseOrderResponse.setWallet_balance(systemConfig.getMinEsimBalanceAtSupplier());
        createPurchaseOrderResponse.setAmount_total(BigDecimal.TEN);

        return createPurchaseOrderResponse;
    }

    public List<com.topos.esim.service.openapi.response.SaleOrder> getSaleOrderStatus(GetSaleOrderStatusRequest request) {
        if(systemConfig.isMockSupplier()){
            return getMockSaleOrderStatus(request);
        }

        Supplier supplier = supplierService.checkCurrentSupplier();

        String url = supplier.getAccessUrl() + "get_sale_order_status";

        HttpEntity<GetSaleOrderStatusRequest> httpEntity = new HttpEntity<GetSaleOrderStatusRequest>(request, buildHttpHeaders(request, supplier.getAccessId(), supplier.getAccessKey()));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);
        log.debug(" : {}", response.getBody());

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

    public List<com.topos.esim.service.openapi.response.SaleOrder> getMockSaleOrderStatus(GetSaleOrderStatusRequest request) {
        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrders = new ArrayList<>();

        for(String customerOrderRef : request.getCustomer_order_ref()){

            SaleOrder saleOrder = new SaleOrder();
            saleOrder.setCustomer_order_ref(customerOrderRef);
            saleOrder.setAmount_total(BigDecimal.ZERO);



            SaleOrderLine orderLine = new SaleOrderLine();
            orderLine.setStatus("delivered");
            orderLine.setDelivered_qty(1);
            orderLine.setCustomer_order_line_ref(customerOrderRef);

            List<Map<String, String>> dataMapList = new ArrayList<>();
            Map<String, String> map = new HashMap<>();
            map.put("qrCodeContent", "LPA:1$dummy.simmesh.com$0Z12J5KKD0VB2ECZDI2UOPQM60CK7GV6");
            map.put("validTime", DateFormatUtils.format(DateUtils.addDays(new Date(), 1), "yyyy-MM-dd HH:mm:ss"));
            dataMapList.add(map);

            orderLine.setData(dataMapList);

            saleOrder.setOrder_lines(List.of(orderLine));

            saleOrders.add(saleOrder);
        }

        return saleOrders;
    }

    public List<SaleOrderEsimQrcode> getSaleOrderEsimQrcode(GetSaleOrderEsimQrcodeRequest request) {
        Supplier supplier = supplierService.checkCurrentSupplier();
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
        if(systemConfig.isMockSupplier()){
            return getMockDataPlanStatus(request);
        }

        Supplier supplier = supplierService.checkCurrentSupplier();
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

    final private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DataPlanStatus getMockDataPlanStatus(GetDataPlanStatusRequest request) {
        DataPlanStatus dataPlanStatus = new DataPlanStatus();
        dataPlanStatus.setData_size(RandomStringUtils.randomNumeric(4));
        dataPlanStatus.setUsed_size(RandomStringUtils.randomNumeric(3));
        dataPlanStatus.setPlan_state("actived");
        dataPlanStatus.setBuy_date(LocalDateTime.now().format(formatter));
        dataPlanStatus.setActive_time(LocalDateTime.now().plusHours(1).format(formatter));
        dataPlanStatus.setExpiry_time(LocalDateTime.now().plusDays(10).format(formatter));
        dataPlanStatus.setPlan_type("Total");
        return dataPlanStatus;
    }

    /**
     * 查询esim在供应商的预存款余额，
     * @return
     */
    public WalletBalance getWalletBalance() {
        Supplier supplier = supplierService.checkCurrentSupplier();
        String url = supplier.getAccessUrl() + "get_wallet_balance";

        HttpEntity<String> httpEntity = new HttpEntity<String>("{}", buildHttpHeaders("{}", supplier.getAccessId(), supplier.getAccessKey(), MediaType.TEXT_PLAIN));

        ResponseEntity<String> response = restTemplate.postForEntity(url, httpEntity, String.class);

        log.debug("getWalletBalance response: {}", response);
        ResultResponse<WalletBalance> resultResponse = JSON.parseObject(response.getBody(), new TypeReference<ResultResponse<WalletBalance>>(){}, JSONReader.Feature.SupportSmartMatch);
        assert resultResponse != null;
        if("ok".equalsIgnoreCase(resultResponse.getStatus())){
            return  resultResponse.getResult();

        }else{
            throw new BizException("get wallet balance error");
        }
    }


}









