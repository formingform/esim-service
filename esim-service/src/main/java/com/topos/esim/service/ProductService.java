package com.topos.esim.service;

import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.ProductCountry;
import com.topos.esim.dao.mapper.EsimProductMapper;
import com.topos.esim.dao.mapper.MerchantMapper;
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


    public EsimProduct findEsimProductByProductId(Long productId) {
        return esimProductMapper.selectByPrimaryKey(productId);
    }

    public List<ProductCountry> listProductCountryByProductId(Long productId) {
        return productCountryMapper.listProductCountryByProductId(productId);
    }

    public void saveProduct(List<EsimProduct> esimProductList) {
        for(EsimProduct esimProduct : esimProductList){
            esimProductMapper(esimProduct);
        }
    }
}
