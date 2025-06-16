package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.OriginProductService;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OriginProductServiceTest {

    @Resource
    private OriginProductService originProductService;


    @Test
    public void test_initData() {
         originProductService.initData();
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
}
