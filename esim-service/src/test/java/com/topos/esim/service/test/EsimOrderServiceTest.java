package com.topos.esim.service.test;

import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.service.EsimOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Collections;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=dev")
public class EsimOrderServiceTest {

    @Resource
    private EsimOrderService esimOrderService;

    @Test
    public void test_getProduct() {
        esimOrderService.saveOrderQrCode(Collections.singletonList(getOrderQrcode()));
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

}
