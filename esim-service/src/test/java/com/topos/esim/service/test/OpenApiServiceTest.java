package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.filter.PropertyFilter;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.OriginProduct;
import com.topos.esim.dao.entity.OriginProductParameter;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.*;
import com.topos.esim.service.openapi.response.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OpenApiServiceTest {

    @Resource
    private OpenApiService openApiService;


    @Resource
    private SupplierService supplierService;


    PropertyFilter filter = (source, key, value) -> {
        if (value == null) {
            return false;
        }
        if(value instanceof  String && ((String) value).isEmpty()){
            return false;
        }
        if(value instanceof List && ((List) value).size() == 0){
            return  false;
        }
        if(value instanceof Map && ((Map) value).isEmpty()){
            return  false;
        }
        return true;
    };
    @Autowired
    private SystemConfig systemConfig;

    @Test
    public void test_getProduct() {
        int start = 0;
        int length = 1000;
        int pageNo = 1;
        int totalCount= 0;
        String productType = "esim";
        int maxWebsiteLength = 0;

        Supplier supplier = supplierService.checkCurrentSupplier();
        while(true){
            List<OriginProduct> originProductList = openApiService.getProductList(supplier, productType, (pageNo-1) * length, length);

            PropertyFilter filter = (source, key, value) -> {
                if (value == null) {
                    return false;
                }
                if(value instanceof  String && ((String) value).isEmpty()){
                    return false;
                }
                if(value instanceof List && ((List) value).size() == 0){
                    return  false;
                }
                if(value instanceof Map && ((Map) value).isEmpty()){
                    return  false;
                }
                return true;
            };

            System.out.println("product size:" + originProductList.size());

            for(OriginProduct originProduct : originProductList){
                for(OriginProductParameter originProductParameter : originProduct.getProductParameters()){
                    if(originProductParameter.getValue().length()>maxWebsiteLength){
                        maxWebsiteLength = originProductParameter.getValue().length();
                    }
                }
            }

            System.out.println("product:" + JSON.toJSONString(originProductList, filter));
            pageNo++;
            totalCount = totalCount + originProductList.size();
            if(originProductList.size()<length){
                break;
            }
        }

        System.out.println("maxWebsiteLength:" + maxWebsiteLength);

        //product total count:879

        System.out.println("product total count:" + totalCount);
    }

    @Test
    public void test_createPurchaseOrder() {

        CreateEsimOrderRequest request = new CreateEsimOrderRequest();
        request.setCustomer_order_ref("89000005");
        request.setPayment_method("prepaid");


        OrderLine orderLine = new OrderLine();
        orderLine.setCustomer_order_line_ref("31134743-2d08-4350-b084-99f62ceb3637");
        orderLine.setProduct_code("0c554e50cf484782ab91ca1f5bc37a66");
        orderLine.setProduct_uom_qty(1);

        List<OrderLine> orderLines = new ArrayList<>();
        orderLines.add(orderLine);
        request.setOrder_lines(orderLines);

        CreatePurchaseOrderResponse response =  openApiService.createPurchaseOrder(request);

        //product total count:879
        System.out.println("create purchase response:" + JSON.toJSONString(response));
    }


    @Test
    public void test_get_sale_order_status() {

        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref( List.of( "7f3acd99-8dd8-44ce-85a8-f7ce152cc247"));



        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

        List<String> responsedOrderIdList = saleOrderList.stream().map(order -> String.valueOf(order.getCustomer_order_ref())).collect(Collectors.toList());
        //product total count:879
        System.out.println("get_sale_order_status response:" + JSON.toJSONString(responsedOrderIdList));
    }


    @Test
    public void test_get_sale_orders_status() {

        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref( List.of( "2946210c-95d0-424d-892b-8f813ce3629c", "52f9ffe7-b0cb-4a0a-b882-37bf2ea3ea47"));



        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

        System.out.println("get_sale_orders_status response:" + JSON.toJSONString(saleOrderList));
        List<String> responsedOrderIdList = saleOrderList.stream().map(order -> String.valueOf(order.getCustomer_order_ref())).collect(Collectors.toList());
        //product total count:879
        System.out.println("get_sale_order_status response:" + JSON.toJSONString(responsedOrderIdList));
    }


    @Test
    public void test_get_sale_order_esim_qrcode() {

        GetSaleOrderEsimQrcodeRequest request = new GetSaleOrderEsimQrcodeRequest();
        request.setCustomer_order_ref("89000002");

        List<SaleOrderEsimQrcode> response =  openApiService.getSaleOrderEsimQrcode(request);

        //product total count:879
        System.out.println("get_sale_order_esim_qrcode response:" + JSON.toJSONString(response));
    }


    @Test
    public void test_getDataPlanStatus() {

        GetDataPlanStatusRequest request = new GetDataPlanStatusRequest();
        request.setCustomer_order_ref("6c21b1e5-5c59-4a5f-aae6-d9419520dc2e");
        request.setCustomer_order_line_ref("6c21b1e5-5c59-4a5f-aae6-d9419520dc2e");
        DataPlanStatus response =  openApiService.getDataPlanStatus(request);

        //product total count:879
        System.out.println("getDataPlanStatus response:" + JSON.toJSONString(response));
    }


    @Test
    public void test_getWalletBalance() {
        WalletBalance balance =  openApiService.getWalletBalance();

        //product total count:879
        System.out.println("getWalletBalance response:" + JSON.toJSONString(balance));
    }


    @Test
    public void test_get_product_price() {

        BigDecimal price = openApiService.getProductPrice("7cfa9e90fb194fc8bb6d1a6405ed72f9");

        System.out.println("test_get_product_price response:" + price.toString());

    }
}
