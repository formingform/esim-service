package com.topos.esim.service;

import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.ProductCountry;
import com.topos.esim.dao.mapper.EsimProductMapper;
import com.topos.esim.dao.mapper.ProductCountryMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ProductService {
    @Resource
    private EsimProductMapper esimProductMapper;

    @Resource
    private ProductCountryMapper productCountryMapper;


    public EsimProduct findEsimProductByProductCode(String productCode) {
        return esimProductMapper.findEsimProductByProductCode(productCode);
    }

    /*public List<ProductCountry> listProductCountryByProductId(Long productId) {
        return productCountryMapper.listProductCountryByProductId(productId);
    }*/

    public List<ProductCountry> listProductCountryByOriginProductCode(String originProductCode) {
        return productCountryMapper.listProductCountryByOriginProductCode(originProductCode);
    }

    public void saveProduct(List<ProductCountry> productCountryList, List<EsimProduct> esimProductList) {

        productCountryMapper.saveBatch(productCountryList);

        esimProductMapper.saveBatch(esimProductList);
    }
}
