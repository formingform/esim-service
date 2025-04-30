package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.dao.entity.ProductAttribute;
import com.topos.esim.dao.mapper.ProductAttributeMapper;
import com.topos.esim.dao.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=dev")

public class ProductServiceTest {

    @Resource
    private ProductMapper productMapper ;

    @Resource
    private ProductAttributeMapper productAttributeMapper ;

    @Test
    public void test_getProductListFromOpenApi() {
        ProductAttribute productAttribute = productAttributeMapper.selectByPrimaryKey("001", "001");
        System.out.println("productAttribute:" + JSON.toJSONString(productAttribute));
    }
}
