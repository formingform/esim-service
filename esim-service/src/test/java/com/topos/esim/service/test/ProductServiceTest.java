package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.dao.entity.Product;
import com.topos.esim.dao.entity.ProductAttribute;
import com.topos.esim.dao.entity.enums.ProductType;
import com.topos.esim.dao.mapper.ProductAttributeMapper;
import com.topos.esim.dao.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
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


    @Test
    public void test_save() {

        Product product = productMapper.selectByPrimaryKey(4L);
        System.out.println("product:" + JSON.toJSONString(product));

        /*product.setId(null);
        product.setProductType(ProductType.EXTEND_CARD_PERIOD);
        product.setProductCode("testcode");

        List<Product> productList = new ArrayList<>();
        productList.add(product);

        productMapper.saveBatch(productList);*/
    }


}
