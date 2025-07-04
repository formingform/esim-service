package com.topos.esim.service;


import com.topos.esim.common.CurrencyConverter;
import com.topos.esim.common.Hash;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.openapi.OpenApiService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
    private SystemConfig systemConfig;

    @Resource
    private SupplierService supplierService;

    @Resource
    private ProductService productService;
    @Autowired
    private EsimProductMapper esimProductMapper;

    @Transactional
    public void syncData(){
        Supplier supplier = supplierService.checkCurrentSupplier();
        int pageSize = 500;

        List<OriginProduct> totalOriginProductList = new ArrayList<>();

        String[] productTypeList = StringUtils.split(supplier.getProductType(), ",");
        for (String productType : productTypeList) {
            int pageNo = 1;
            while(true){
                List<OriginProduct> originProductList = openApiService.getProductList(supplier, productType, (pageNo-1) * pageSize, pageSize);
                totalOriginProductList.addAll(originProductList);
                if(originProductList.size()<pageSize){
                    break;
                }
                pageNo++;
            }
        }
        log.info("sync product data size:{}", totalOriginProductList.size());
        this.save(supplier, totalOriginProductList);
    }

    //全量推送
    @Transactional
    public void save(Supplier supplier, List<OriginProduct> originProductList){
        if(originProductList.isEmpty()){
            return;
        }



        List<OriginProductAttribute> originProductAttributeList = new ArrayList<>();
        List<OriginProductParameter> originProductParameterList = new ArrayList<>();
        List<OriginVariant> originVariantList = new ArrayList<>();
        List<OriginVariantAttribute> originVariantAttributeList = new ArrayList<>();

        List<ProductCountry> productCountryList = new ArrayList<>();
        List<EsimProduct> esimProductList = new ArrayList<>();

        for(OriginProduct originProduct : originProductList){
            originProduct.getProductAttributes().forEach(originProductAttribute -> {
                originProductAttribute.setProductCode(originProduct.getProductCode());
            });
            originProductAttributeList.addAll(originProduct.getProductAttributes());

            String planType = "";
            String countryCode = "";
            String dataSize = "0";
            String mcc = "";
            String throttledSpeed = "";

            for (OriginProductParameter originProductParameter : originProduct.getProductParameters()) {
                originProductParameter.setProductCode(originProduct.getProductCode());

                if ("plan_type".equals(originProductParameter.getCode())) {
                    planType = originProductParameter.getValue();
                } else if ("country_code".equals(originProductParameter.getCode())) {
                    countryCode = originProductParameter.getValue();
                }else if ("data_size".equals(originProductParameter.getCode())) {
                    dataSize = originProductParameter.getValue();
                }else if ("mcc".equals(originProductParameter.getCode())) {
                    if(originProductParameter.getValue().length()>128){
                        log.warn("mcc length exceeds 128, product_code:{}, mcc:{}", originProduct.getProductCode(), originProductParameter.getValue());
                    }
                    mcc = StringUtils.substring(originProductParameter.getValue(),0,128);
                }
            }

            String websiteDescription = originProduct.getWebsiteDescription();
            String websiteDescriptionUpperCase = websiteDescription.toUpperCase();

            boolean supportHotspotSharing = false;
            if(StringUtils.containsAnyIgnoreCase(websiteDescription, "Hotspot sharing:support") || StringUtils.containsAnyIgnoreCase(websiteDescription, "支持热点分享")){
                supportHotspotSharing = true;
            }

            throttledSpeed = StringUtils.substringBetween(websiteDescription, "throttled into ", " ");
            if(StringUtils.isEmpty(throttledSpeed)){
                throttledSpeed = StringUtils.substringBetween(websiteDescription, "之后降速为", "kbps");
                if(StringUtils.isNotEmpty(throttledSpeed)){
                    throttledSpeed = throttledSpeed + "kbps";
                }
            }


            String[] countryCodeList = countryCode.split(";");
            List<Country> countryList = countryMapper.listCountryByCountryCode(countryCodeList);



            /*if(originProduct.getProductCode().equalsIgnoreCase("2cb07243-3239-49c5-b1ca-be3a95e36cfa")){
                log.debug("中文...");
            }
            */

            for(Country country : countryList){
                ProductCountry productCountry = new ProductCountry();
                productCountry.setProductType("esim");
                productCountry.setOriginProductCode(originProduct.getProductCode());
                productCountry.setCountryCode(country.getCountryCode());
                productCountry.setCountryName(country.getCountryName());
                productCountry.setHotspotSharing(supportHotspotSharing);

                String provider = null;
                String network = null;
                String apn = null;

                String eachCountryDesc = "";
                String[] aliasList = country.getAlias().split(",");

                for(String alias : aliasList){
                    int start  = websiteDescriptionUpperCase.indexOf(alias.toUpperCase()+"-");
                    if(start > 0){
                        int end = websiteDescriptionUpperCase.indexOf("；", start);

                        if(end > start){

                            //Taiwan (China)-Chunghwa，Network-4G/5G，APN-mobile.three.com.hk
                            eachCountryDesc = websiteDescription.substring(start, end);


                            provider = StringUtils.substringBetween(eachCountryDesc, "-", "，");
                            productCountry.setProvider(provider);

                            network = StringUtils.substringBetween(eachCountryDesc, "Network-", "，");
                            productCountry.setNetwork(network);

                            apn = StringUtils.substringAfter(eachCountryDesc, "APN-");

                            productCountry.setApn(apn);

                            break;
                        }
                    }

                    start  = websiteDescriptionUpperCase.indexOf(alias.toUpperCase()+"运营商为");
                    if(start > 0) {
                        int end = websiteDescriptionUpperCase.indexOf("；", start);
                        if (end > start) {
                            //Taiwan (China)-Chunghwa，Network-4G/5G，APN-mobile.three.com.hk
                            eachCountryDesc = websiteDescription.substring(start, end);

                            provider =  StringUtils.substringBetween(eachCountryDesc, "运营商为", "，");

                            productCountry.setProvider(provider);

                            network =  StringUtils.substringBetween(eachCountryDesc, "网络为", "，");
                            productCountry.setNetwork(network);

                            apn = StringUtils.substringAfter(eachCountryDesc, "APN：");

                            productCountry.setApn(apn);
                            break;
                        }
                    }
                }

                productCountryList.add(productCountry);
            }



            originProductParameterList.addAll(originProduct.getProductParameters());

            for (OriginVariant variant : originProduct.getVariants()) {
                //variant是否下架，跟随product
                variant.setOffShelve(originProduct.getOffShelve());

                EsimProduct esimProduct = new EsimProduct();

                esimProduct.setProductCode(Hash.MD5.checksum(variant.getVariantCode()));
                //区域（国家名称）+ dataSize + days + PlanType

                esimProduct.setSupplierName(supplier.getSupplierName());
                esimProduct.setOriginProductCode(originProduct.getProductCode());
                esimProduct.setOriginVariantCode(variant.getVariantCode());
                esimProduct.setSupplyPrice(variant.getSupplyPrice());
                esimProduct.setCurrency(variant.getCurrency());
                esimProduct.setThrottledSpeed(throttledSpeed);
                esimProduct.setPlanType(planType);
                esimProduct.setDataSize(dataSize);
                esimProduct.setMcc(mcc);
                //跟随variant
                esimProduct.setOffShelve(variant.getOffShelve());

                originProduct.setOffShelve(originProduct.getOffShelve());
                variant.setProductCode(originProduct.getProductCode());
                for (OriginVariantAttribute originVariantAttribute : variant.getVariantAttributes()) {
                    originVariantAttribute.setVariantCode(variant.getVariantCode());
                    if ("billing_period".equals(originVariantAttribute.getCode())) {
                        esimProduct.setDays(Integer.parseInt(originVariantAttribute.getValue()));
                    }
                }

                originVariantAttributeList.addAll(variant.getVariantAttributes());

                //解析后的商品
                String customProductName = variant.getVariantName();
                if(StringUtils.indexOf(variant.getVariantName(), "-")>0){
                    customProductName = StringUtils.substringBefore(variant.getVariantName(), "-");
                }else if(StringUtils.indexOf(variant.getVariantName(), " ")>0){
                    customProductName = StringUtils.substringBefore(variant.getVariantName(), " ");
                }

                esimProduct.setProductName(customProductName + " " + dataSize + " " + esimProduct.getDays() + " " + planType);
                //esimProduct.setProductCountryList(productCountryList);
                esimProductList.add(esimProduct);
            }
            originVariantList.addAll(originProduct.getVariants());
        }

        if(CollectionUtils.isNotEmpty(originProductList)){
            originProductMapper.saveBatch(originProductList);
        }


        if(CollectionUtils.isNotEmpty(originProductAttributeList)){
            originProductAttributeMapper.saveBatch(originProductAttributeList);
        }


        if(CollectionUtils.isNotEmpty(originProductParameterList)){
            originProductParameterMapper.saveBatch(originProductParameterList);
        }

        if(CollectionUtils.isNotEmpty(originVariantList)){
            originVariantMapper.saveBatch(originVariantList);
        }

        if(CollectionUtils.isNotEmpty(originVariantAttributeList)){
            originVariantAttributeMapper.saveBatch(originVariantAttributeList);
        }

        if(CollectionUtils.isNotEmpty(esimProductList)){
            productService.saveProduct(productCountryList, esimProductList);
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
            originProduct.setProductAttributes(originProductAttributeMapper.listByProductCode(originProduct.getProductCode()));
            originProduct.setProductParameters(originProductParameterMapper.listByProductCode(originProduct.getProductCode()));

            originProduct.setVariants(originVariantMapper.listByProductCode(originProduct.getProductCode()));

            for (OriginVariant originVariant : originProduct.getVariants()) {
                originVariant.setVariantAttributes(originVariantAttributeMapper.listByVariantCode(originVariant.getVariantCode()));
                //展示给用户时，用USDT
                originVariant.setCurrency(CurrencyConverter.convertToUSDT(originVariant.getCurrency()));
            }
        }
        return originProductList;
    }

    public OriginVariant findByVariantCode(String variantCode) {
        return originVariantMapper.findByVariantCode(variantCode);
    }


    @Transactional
    public void updateVariantPrice(List<OriginVariantPrice> originVariantPriceList) {
        if(CollectionUtils.isNotEmpty(originVariantPriceList)){
            List<EsimProduct> esimProductList = new ArrayList<>();

            for(OriginVariantPrice originVariantPrice : originVariantPriceList){
                EsimProduct esimProduct = new EsimProduct();
                //产品编码(实际山是变体编码)
                esimProduct.setProductCode(Hash.MD5.checksum(originVariantPrice.getProductCode()));
                esimProduct.setSupplyPrice(originVariantPrice.getPrice());
                esimProduct.setCurrency(originVariantPrice.getCurrency());

                esimProductList.add(esimProduct);
            }
            originVariantMapper.updateVariantSupplyPrice(originVariantPriceList);
            esimProductMapper.updateSupplyPrice(esimProductList);

        }

    }

    @Transactional
    public void offShelveVariant(List<String> variants) {
        if(CollectionUtils.isNotEmpty(variants)){
            originVariantMapper.offShelveVariant(variants);
            esimProductMapper.offShelveVariant(variants);
        }
    }
}
