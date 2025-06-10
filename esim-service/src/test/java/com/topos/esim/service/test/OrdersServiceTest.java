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


    @Resource
    private AppConfigMapper appConfigMapper;

    @Test
    public void test_saveOrderQrcoce() {
        orderService.saveOrderQrCode(Collections.singletonList(getOrderQrcode()));
    }

    private OrderQrcode getOrderQrcode() {
        OrderQrcode qrcode = new OrderQrcode();
        qrcode.setEsimOrderId(13L);
        qrcode.setUid("60538cf9-0204-469c-8056-9f8799bcb5d8");
        qrcode.setApn(null);
        qrcode.setPuk(null);
        qrcode.setPin(null);
        qrcode.setPlanId("2240207586006142977");
        qrcode.setQrcodeContent("LPA:1$DUMMY.SIMMESH.COM$VS8EX0V4VLVMBWMT8YS8TSHTK169TEUQ");
        qrcode.setValidTime(null);
        qrcode.setStatus("no_active");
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
    public void get_Appconfig() {

        AppConfig appConfig = appConfigMapper.selectByApiKey("adafeiw23423");
        System.out.println("appConfig:" + JSON.toJSONString(appConfig));

        /*product.setId(null);
        product.setProductType(ProductType.EXTEND_CARD_PERIOD);
        product.setProductCode("testcode");

        List<Product> productList = new ArrayList<>();
        productList.add(product);

        productMapper.saveBatch(productList);*/
    }


}
