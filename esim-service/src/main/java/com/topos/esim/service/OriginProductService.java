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
public class OriginProductService {

    @Resource
    private OriginProductMapper originProductMapper;


    @Resource
    private OriginProductAttributeMapper originProductAttributeMapper;

    @Resource
    private OriginProductParameterMapper originProductParameterMapper;


    @Resource
    private OriginVariantMapper originVariantMapper;

    @Resource
    private OriginVariantAttributeMapper originVariantAttributeMapper;

    @Resource
    private CountryMapper countryMapper;

    @Resource
    private OpenApiService openApiService;
    @Resource
    private SysConfig sysConfig;

    @Transactional
    public void initData(){
        if (originProductMapper.listAllCount() > 0 ) {
            return;
        }

        int pageSize = 500;

        List<OriginProduct> totalOriginProductList = new ArrayList<>();

        List<String> productTypeList = sysConfig.getSupportEsimProductType();
        for (String productType : productTypeList) {
            int pageNo = 1;
            while(true){
                List<OriginProduct> originProductList = openApiService.getProductList(productType, (pageNo-1) * pageSize, pageSize);
                totalOriginProductList.addAll(originProductList);
                if(originProductList.size()<pageSize){
                    break;
                }
                pageNo++;
            }
        }
        log.info("init product data size:{}", totalOriginProductList.size());
        this.save(totalOriginProductList);
    }

    @Transactional
    public void save(List<OriginProduct> originProductList){
        if(originProductList.isEmpty()){
            return;
        }
        List<OriginProductAttribute> originProductAttributeList = new ArrayList<>();
        List<OriginProductParameter> originProductParameterList = new ArrayList<>();
        List<OriginVariant> originVariantList = new ArrayList<>();
        List<OriginVariantAttribute> originVariantAttributeList = new ArrayList<>();



        for(OriginProduct originProduct : originProductList){
            originProduct.getOriginProductAttributes().forEach(originProductAttribute -> {
                originProductAttribute.setProductCode(originProduct.getProductCode());});
            originProductAttributeList.addAll(originProduct.getOriginProductAttributes());

            originProduct.getOriginProductParameters().forEach(originProductParameter -> {
                originProductParameter.setProductCode(originProduct.getProductCode());});
            originProductParameterList.addAll(originProduct.getOriginProductParameters());

            originProduct.getOriginVariants().forEach(
                    variant -> {
                        variant.setProductCode(originProduct.getProductCode());
                        variant.getOriginVariantAttributes().forEach(originVariantAttribute -> originVariantAttribute.setVariantCode(variant.getVariantCode()));
                        originVariantAttributeList.addAll(variant.getOriginVariantAttributes());
                    }
            );
            originVariantList.addAll(originProduct.getOriginVariants());
        }
        if(!originProductAttributeList.isEmpty()){
            originProductMapper.saveBatch(originProductList);
        }


        if(!originProductParameterList.isEmpty()){
            originProductAttributeMapper.saveBatch(originProductAttributeList);
        }


        if(!originVariantList.isEmpty()){
            originProductParameterMapper.saveBatch(originProductParameterList);
        }


        if(!originVariantAttributeList.isEmpty()){
            originVariantMapper.saveBatch(originVariantList);
        }


        if(!originProductList.isEmpty()){
            originVariantAttributeMapper.saveBatch(originVariantAttributeList);
        }




    }

    public List<OriginProduct> listProductByCountryIso(String countryIso) {
        //List<String> productTypeList = sysConfig.getSupportEsimProductType();

        List<OriginProduct> originProductList = null;
        if(StringUtils.isEmpty(countryIso)){
            originProductList = originProductMapper.listAll();
        }else{
            originProductList =  originProductMapper.listByCountryIso(countryIso);
        }
        for (OriginProduct originProduct : originProductList) {
            originProduct.setOriginProductAttributes(originProductAttributeMapper.listByProductCode(originProduct.getProductCode()));
            originProduct.setOriginProductParameters(originProductParameterMapper.listByProductCode(originProduct.getProductCode()));

            originProduct.setOriginVariants(originVariantMapper.listByProductCode(originProduct.getProductCode()));

            for (OriginVariant originVariant : originProduct.getOriginVariants()) {
                originVariant.setOriginVariantAttributes(originVariantAttributeMapper.listByVariantCode(originVariant.getVariantCode()));
                //展示给用户时，用USDT
                originVariant.setCurrency(CurrencyConverter.convertToUSDT(originVariant.getCurrency()));
            }
        }
        return originProductList;
    }

    public OriginVariant findByVariantCode(String variantCode) {
        return originVariantMapper.findByVariantCode(variantCode);
    }


    public void saveVariantPrice(List<OriginVariantPrice> originVariantPriceList) {
        if(!originVariantPriceList.isEmpty()){
            originVariantMapper.saveVariantPrice(originVariantPriceList);
        }

    }
}
