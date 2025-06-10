package com.topos.esim.service.test;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.dao.entity.OriginProduct;
import com.topos.esim.dao.entity.OriginProductAttribute;
import com.topos.esim.dao.mapper.OriginProductAttributeMapper;
import com.topos.esim.dao.mapper.OriginProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class OriginOriginOriginProductServiceTest {

    @Resource
    private OriginProductMapper originProductMapper;

    @Resource
    private OriginProductAttributeMapper originProductAttributeMapper;

    @Test
    public void test_getProductListFromOpenApi() {
        OriginProductAttribute originProductAttribute = originProductAttributeMapper.selectByPrimaryKey("001", "001");
        System.out.println("productAttribute:" + JSON.toJSONString(originProductAttribute));
    }


    @Test
    public void test_save() {

        OriginProduct originProduct = originProductMapper.selectByPrimaryKey(4L);
        System.out.println("product:" + JSON.toJSONString(originProduct));

        /*product.setId(null);
        product.setProductType(ProductType.EXTEND_CARD_PERIOD);
        product.setProductCode("testcode");

        List<Product> productList = new ArrayList<>();
        productList.add(product);

        productMapper.saveBatch(productList);*/
    }


}
