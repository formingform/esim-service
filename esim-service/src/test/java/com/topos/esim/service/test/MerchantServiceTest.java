package com.topos.esim.service.test;


import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.enums.PayType;
import com.topos.esim.dao.entity.MerchantProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.RichMerchantProduct;
import com.topos.esim.dao.entity.Token;
import com.topos.esim.dao.mapper.TokenMapper;
import com.topos.esim.service.ChainTransactionService;
import com.topos.esim.service.KmsAccountService;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.NetworkService;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.pojo.ProductPojo;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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


    @Resource
    private ChainTransactionService chainTransactionService;

    @Resource
    private KmsAccountService kmsAccountService;


    @Test
    public void test_getBalance(){
        web3jClient.init(networkService.listAll());
        Token token = tokenMapper.findToken(1, PayCurrency.USDC);


        token.setContract("0x229b68722bF16CCc7186Dc8760b3D8C5980fe609");

        BigDecimal balance = merchantService.getBalance(token, "0xd97F0D2537800BFBb78D9d7Cf087f4A397CbCc3B");

        System.out.println("balance: " + balance);
    }

    @Test
    public void test_updateBathc(){
        web3jClient.init(networkService.listAll());

        kmsAccountService.initKmsAccountService();

        chainTransactionService.initChainTransactionQueue();

        String merchantId = "test_k001";
        String merchantOrderRef = UUID.randomUUID().toString();
        String productCode = "c8a7dadbb790d80907e448af3b1ab486";
        PayType payType = PayType.PREPAY;
        PayCurrency payCurrency = PayCurrency.USDT;
        String receiveAuthorization = null;
        String callBackUrl = null;

        Orders orders = merchantService.createOrder(merchantId, merchantOrderRef, productCode, payType, payCurrency, receiveAuthorization, callBackUrl);
        System.out.println(JSON.toJSONString(orders));

    }


    @Test
    public void test_createOrder(){
        web3jClient.init(networkService.listAll());

        kmsAccountService.initKmsAccountService();

        chainTransactionService.initChainTransactionQueue();

        String merchantId = "test_k001";
        String merchantOrderRef = UUID.randomUUID().toString();
        String productCode = "c8a7dadbb790d80907e448af3b1ab486";
        PayType payType = PayType.PREPAY;
        PayCurrency payCurrency = PayCurrency.USDT;
        String receiveAuthorization = null;
        String callBackUrl = null;

        Orders orders = merchantService.createOrder(merchantId, merchantOrderRef, productCode, payType, payCurrency, receiveAuthorization, callBackUrl);
        System.out.println(JSON.toJSONString(orders));

    }
    @Test
    public void test_listRichMerchantProductDetailByMerchantIdBetter(){
        // 开始时间
        long stime = System.currentTimeMillis();
        List<RichMerchantProduct> richMerchantProductList = merchantService.listRichMerchantProductDetailByMerchantIdBetter("eip3009_kHxy1m", "SG", 0, 10);
        List<ProductPojo> productPojoList  = ProductPojo.convert(richMerchantProductList);

        // 结束时间
        long etime = System.currentTimeMillis();
        // 计算执行时间
        System.out.printf("执行时长：%d 毫秒.", (etime - stime));

        System.out.println("richMerchantProductList: " + JSON.toJSONString(productPojoList));

        //--------------
        // 开始时间3
        long stime3 = System.currentTimeMillis();
        List<RichMerchantProduct> richMerchantProductList3 = merchantService.listRichMerchantProductDetailByMerchantIdBest("eip3009_kHxy1m", "SG", 0, 10);
        List<ProductPojo> productPojoList3  = ProductPojo.convert(richMerchantProductList3);
        // 结束时间3
        long etime3 = System.currentTimeMillis();
        // 计算执行时间
        System.out.printf("执行时长3：%d 毫秒.", (etime3 - stime3));

        System.out.println("merchantProductList: " + JSON.toJSONString(productPojoList3));

        //--------------
        // 开始时间2
        long stime2 = System.currentTimeMillis();
        List<MerchantProduct> merchantProductList = merchantService.listMerchantProductDetailByMerchantId("eip3009_kHxy1m", "SG", 0, 10);
        List<ProductPojo> productPojoList2  = ProductPojo.convert2(merchantProductList);
         // 结束时间2
        long etime2 = System.currentTimeMillis();
        // 计算执行时间
        System.out.printf("执行时长2：%d 毫秒.", (etime2 - stime2));

        System.out.println("merchantProductList: " + JSON.toJSONString(productPojoList2));



    }


}
