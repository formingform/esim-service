package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Collections;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OrdersServiceTest {

    @Resource
    private OrderService orderService;



    @Test
    public void test_saveOrderQrcoce() {
        orderService.saveOrderQrCode(Collections.singletonList(getOrderQrcode()));
    }

    private OrderQrcode getOrderQrcode() {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setOrderId(13L);

        qrcode.setQrcodeContent("LPA:1$DUMMY.SIMMESH.COM$VS8EX0V4VLVMBWMT8YS8TSHTK169TEUQ");
        qrcode.setValidTime("2025-09-01");

        return qrcode;
    }


    @Test
    public void test_getOrder() {
        Orders orders = orderService.findOrder(71L);
        System.out.println("esimOrder:" + JSON.toJSONString(orders));

        if(orders.getStatus() == Orders.Status.PREPAY_FAIL){
            System.out.println("1111:" + Orders.Status.PREPAY_FAIL);
        }else{
            System.out.println("2222");
        }



    }






}
