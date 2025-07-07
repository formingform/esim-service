package com.topos.esim.service.test;


import com.topos.esim.dao.entity.RichOrders;
import com.topos.esim.service.NotifyService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class NotifyServiceTest {

    @Resource
    private NotifyService notifyService;

    @Test
    public void test_notify(){
        List<RichOrders> richOrdersList = notifyService.listRichOrderWithQrCodeAndLatestStatusToNotify();

        notifyService.notifyMerchant(richOrdersList);
    }




}
