package com.topos.esim.service.test;

import com.topos.esim.service.NetworkService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class ReusableStandardCollateralPaymentContractTest {
    @Resource
    private Web3jClient web3jClient;

    @Resource
    private NetworkService networkService;


    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Test
    public void test_isSupportedToken() {
        web3jClient.init(networkService.listAll());

        Boolean token1 = reusableStandardCollateralPaymentContract.isSupportedToken(1);

        System.out.println("tokenType 1 is supported? :" + token1);


        Boolean token2 = reusableStandardCollateralPaymentContract.isSupportedToken(2);

        System.out.println("tokenType 2 is supported? :" + token2);
    }
}
