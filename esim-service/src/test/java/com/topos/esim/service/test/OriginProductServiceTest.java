package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.TypeReference;
import com.google.common.base.Charsets;
import com.google.common.io.Files;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OriginProduct;
import com.topos.esim.dao.entity.Supplier;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.OriginProductService;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.kms.KmsService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OriginProductServiceTest {

    @Resource
    private OriginProductService originProductService;


    @Resource
    private SystemConfig systemConfig;
    @Resource
    private KmsService kmsService;

    @Resource
    private SupplierService supplierService;



    @Test
    public void test_syncData_() {

        originProductService.syncData();

    }


    @Test
    public void test_parseData() {

        String eachCountryDesc = "";

        String provider = StringUtils.substringBetween(eachCountryDesc, "-", "，");

        System.out.println("provider:" + provider);

        String network = StringUtils.substringBetween(eachCountryDesc, "Network-", "，");
        System.out.println("network:" + network);

        String apn = StringUtils.substringAfter(eachCountryDesc, "APN-");
        System.out.println("apn:" + apn);

    }



    @Test void test_parseData2() throws IOException {

        List<String> productTypeList = new ArrayList<>();
        productTypeList.add("esim");

        String data = Files.asCharSource(new File("d://downloads/product.txt"), Charsets.UTF_8).read();



        List<OriginProduct> supportOriginProductList = new ArrayList<>();
        List<OriginProduct> tempOriginProductList = JSON.parseObject(data,  new TypeReference<List<OriginProduct>>(){}, JSONReader.Feature.SupportSmartMatch);
        for(OriginProduct originProduct : tempOriginProductList){
            if(productTypeList.contains(originProduct.getProductType().getType())){
                supportOriginProductList.add(originProduct);
            }

        }

        Supplier supplier = supplierService.checkCurrentSupplier();
        originProductService.save(supplier, supportOriginProductList);

    }

    @Test
    public void test_parseData3() throws IOException {
        String websiteDescription = "*本产品不限流量，每日高速流量1GB，之后降速为128kbps <br>*支持热点分享 <br>*本产品覆盖的国家地区及网络运营商如下：<br>中国运营商为China Mobile，网络为4G/5G，APN：plus.4g 身份验证类型：CHAPss, APN类型：ai,sms233；";
        boolean supportHotspotSharing = false;
        if(StringUtils.containsAnyIgnoreCase(websiteDescription, "Hotspot sharing:support") || StringUtils.containsAnyIgnoreCase(websiteDescription, "支持热点分享")){
            supportHotspotSharing = true;
        }

        String throttledSpeed = StringUtils.substringBetween(websiteDescription, "throttled into ", " ");
        if(StringUtils.isEmpty(throttledSpeed)){
            throttledSpeed = StringUtils.substringBetween(websiteDescription, "之后降速为", "kbps") + "kpbs";
        }

    }
}
