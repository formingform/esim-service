package com.topos.esim.service;


import com.topos.esim.common.CurrencyConverter;
import com.topos.esim.common.SysConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.openapi.OpenApiService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ProductService {

    @Resource
    private ProductMapper productMapper;


    @Resource
    private ProductAttributeMapper productAttributeMapper;

    @Resource
    private ProductParameterMapper productParameterMapper;


    @Resource
    private VariantMapper variantMapper;

    @Resource
    private VariantAttributeMapper variantAttributeMapper;

    @Resource
    private CountryMapper countryMapper;

    @Resource
    private OpenApiService openApiService;
    @Resource
    private SysConfig sysConfig;

    @Transactional
    public void initData(){
        if (productMapper.listAllCount() > 0 ) {
            return;
        }

        int pageSize = 500;

        List<Product> totalProductList = new ArrayList<>();

        List<String> productTypeList = sysConfig.getSupportEsimProductType();
        for (String productType : productTypeList) {
            int pageNo = 1;
            while(true){
                List<Product> productList = openApiService.getProductList(productType, (pageNo-1) * pageSize, pageSize);
                totalProductList.addAll(productList);
                if(productList.size()<pageSize){
                    break;
                }
                pageNo++;
            }
        }
        log.info("init product data size:{}",totalProductList.size());
        this.save(totalProductList);
    }

    @Transactional
    public void save(List<Product> productList){
        List<ProductAttribute> productAttributeList = new ArrayList<>();
        List<ProductParameter> productParameterList = new ArrayList<>();
        List<Variant> variantList = new ArrayList<>();
        List<VariantAttribute> variantAttributeList = new ArrayList<>();

        for(Product product : productList){
            product.getProductAttributes().forEach(productAttribute -> {productAttribute.setProductCode(product.getProductCode());});
            productAttributeList.addAll(product.getProductAttributes());

            product.getProductParameters().forEach(productParameter -> {productParameter.setProductCode(product.getProductCode());});
            productParameterList.addAll(product.getProductParameters());

            product.getVariants().forEach(
                    variant -> {
                        variant.setProductCode(product.getProductCode());
                        variant.getVariantAttributes().forEach(variantAttribute -> variantAttribute.setVariantCode(variant.getVariantCode()));
                        variantAttributeList.addAll(variant.getVariantAttributes());
                    }
            );
            variantList.addAll(product.getVariants());
        }
        if(!productAttributeList.isEmpty()){
            productMapper.saveBatch(productList);
        }


        if(!productParameterList.isEmpty()){
            productAttributeMapper.saveBatch(productAttributeList);
        }


        if(!variantList.isEmpty()){
            productParameterMapper.saveBatch(productParameterList);
        }


        if(!variantAttributeList.isEmpty()){
            variantMapper.saveBatch(variantList);
        }


        if(!productList.isEmpty()){
            variantAttributeMapper.saveBatch(variantAttributeList);
        }

    }

    public List<Product> listProductByCountryIso(String countryIso) {
        //List<String> productTypeList = sysConfig.getSupportEsimProductType();

        List<Product> productList = null;
        if(StringUtils.isEmpty(countryIso)){
            productList = productMapper.listAll();
        }else{
            productList =  productMapper.listByCountryIso(countryIso);
        }
        for (Product product : productList) {
            product.setProductAttributes(productAttributeMapper.listByProductCode(product.getProductCode()));
            product.setProductParameters(productParameterMapper.listByProductCode(product.getProductCode()));

            product.setVariants(variantMapper.listByProductCode(product.getProductCode()));

            for (Variant variant : product.getVariants()) {
                variant.setVariantAttributes(variantAttributeMapper.listByVariantCode(variant.getVariantCode()));
                //展示给用户时，用USDT
                variant.setCurrency(CurrencyConverter.convertToUSDT(variant.getCurrency()));
            }
        }
        return productList;
    }

    public Variant findByVariantCode(String variantCode) {
        return variantMapper.findByVariantCode(variantCode);
    }


    public void saveVariantPrice(List<ProductPrice> productPriceList) {
        if(!productPriceList.isEmpty()){
            variantMapper.saveVariantPrice(productPriceList);
        }

    }
}
