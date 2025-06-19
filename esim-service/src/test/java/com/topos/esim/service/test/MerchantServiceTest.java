package com.topos.esim.service.test;


import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.MerchantProduct;
import com.topos.esim.dao.entity.Token;
import com.topos.esim.dao.mapper.TokenMapper;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.NetworkService;
import com.topos.esim.service.chain.util.Web3jClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class MerchantServiceTest {

    @Resource
    private Web3jClient web3jClient;
    @Resource
    private  MerchantService merchantService;

    @Resource
    private NetworkService networkService;

    @Resource
    private TokenMapper tokenMapper;

    @Test
    public void test_getBalance(){
        web3jClient.init(networkService.listAll());
        Token token = tokenMapper.findToken(1, PayCurrency.USDC);

        BigDecimal balance = merchantService.getBalance(token, "0xa55008cF4Fb5aA1a777012191452050Be8336e5F");

        System.out.println("balance: " + balance);
    }



}
