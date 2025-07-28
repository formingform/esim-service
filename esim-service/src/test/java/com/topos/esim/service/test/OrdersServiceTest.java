package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.MerchantProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OrdersServiceTest {

    @Resource
    private OrderService orderService;

    @Resource
    private MerchantService merchantService;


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


    @Test
    public void test_createOder() {
        MerchantProduct merchantProduct = merchantService.checkMerchantProductDetailByMerchantIdAndProductCode("eip3009_kHxy1m", "a964a3ed-67a8-45de-b588-50ccd226b42a");



        Orders orders = orderService.createOrder(merchantProduct,"0x01", "12232", PayCurrency.USDC, "");

        System.out.println("order ID:" + orders.getId());


    }


    @Test
    public void test_batchUpdate4submitSuccess() {
        List<Long> ids = new ArrayList<>();
        ids.add(73L);
        ids.add(74L);
        List<Orders> ordersList = orderService.listByIds(ids);
        orderService.batchUpdate4submitSuccess(ordersList);

    }


    @Test
    public void test_listTopByStatus() {
        List<Orders> orders = orderService.listTopByStatus(5, Orders.Status.PREPAY_FAIL, Orders.Status.COMPLETE_FAIL);

        for (Orders order : orders) {
            System.out.println("orderID:" + order.getId());
        }


    }
}
