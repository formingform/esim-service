package com.topos.esim.service;


import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.HashUtil;
import com.topos.esim.common.CurrencyConverter;
import com.topos.esim.common.Hash;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.openapi.OpenApiService;
import io.swagger.v3.oas.models.media.UUIDSchema;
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
    private SystemConfig systemConfig;

    @Resource
    private SupplierService supplierService;

    @Resource
    private ProductService productService;

    @Transactional
    public void initData(){
        if (originProductMapper.listAllCount() > 0 ) {
            return;
        }

        int pageSize = 500;

        List<OriginProduct> totalOriginProductList = new ArrayList<>();

        List<String> productTypeList = systemConfig.getSupplierProductType();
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
                    mcc = originProductParameter.getValue();
                }
            }

            String websiteDescription = originProduct.getWebsiteDescription();
            String websiteDescriptionUpperCase = websiteDescription.toUpperCase();

            boolean supportHotspotSharing = false;
            if(StringUtils.containsAnyIgnoreCase(websiteDescription, "Hotspot sharing:support")){
                supportHotspotSharing = true;
            }

            throttledSpeed = StringUtils.substringBetween(websiteDescription, "throttled into ", " ");


            String[] countryCodeList = countryCode.split(";");
            List<Country> countryList = countryMapper.listCountryByCountryCode(countryCodeList);




            for(Country country : countryList){
                ProductCountry productCountry = new ProductCountry();
                productCountry.setProductType("esim");
                productCountry.setOriginProductCode(originProduct.getProductCode());
                productCountry.setCountryCode(country.getCountryCode());
                productCountry.setCountryName(country.getCountryName());
                productCountry.setHotspotSharing(supportHotspotSharing);

                String eachCountryDesc = "";
                String[] aliasList = country.getAlias().split(",");

                for(String alias : aliasList){
                    int start  = websiteDescriptionUpperCase.indexOf(alias.toUpperCase()+"-");
                    if(start > 0){
                        int end = websiteDescriptionUpperCase.indexOf("；", start);

                        if(end > start){

                            //Taiwan (China)-Chunghwa，Network-4G/5G，APN-mobile.three.com.hk
                            eachCountryDesc = websiteDescription.substring(start, end);


                            String provider = StringUtils.substringBetween(eachCountryDesc, "-", "，");
                            if(StringUtils.isEmpty(provider)){
                                provider = StringUtils.substringBetween(eachCountryDesc, "运营商为", "，");
                            }
                            productCountry.setProvider(provider);

                            String network = StringUtils.substringBetween(eachCountryDesc, "Network-", "，");
                            if(StringUtils.isEmpty(network)){
                                network = StringUtils.substringBetween(eachCountryDesc, "网络为", "，");
                            }
                            productCountry.setNetwork(network);

                            String apn = StringUtils.substringAfter(eachCountryDesc, "APN-");
                            if(StringUtils.isEmpty(apn)){
                                apn = StringUtils.substringBetween(eachCountryDesc, "APN：", "，");
                            }

                            productCountry.setApn(apn);

                            /*String[] dataGroup = eachCountryDesc.split("，");
                            for(String data : dataGroup){
                                String[] pair = data.split("-");
                                if(pair.length != 2){
                                    log.error("cannot parse origin product: {} websiteDescription: {}", originProduct.getProductCode(), websiteDescription);
                                    continue;
                                }
                                if(pair[0].equalsIgnoreCase(alias)){
                                    String provider = pair[1];
                                    productCountry.setProvider(provider);
                                }else if(pair[0].equalsIgnoreCase("Network")){
                                    String network = pair[1];
                                    productCountry.setNetwork(network);
                                }else if(pair[0].equalsIgnoreCase("APN")) {
                                    String apn = pair[1];
                                    productCountry.setApn(apn);
                                }
                            }*/
                            break;
                        }
                    }

                }

                productCountryList.add(productCountry);
            }



            originProductParameterList.addAll(originProduct.getProductParameters());

            for (OriginVariant variant : originProduct.getVariants()) {
                EsimProduct esimProduct = new EsimProduct();


                esimProduct.setProductCode(Hash.MD5.checksum(variant.getVariantCode()));
                //区域（国家名称）+ dataSize + days + PlanType


                esimProduct.setSupplierId(systemConfig.getSupplierId());
                esimProduct.setOriginProductCode(originProduct.getProductCode());
                esimProduct.setOriginVariantCode(variant.getVariantCode());
                esimProduct.setSupplyPrice(variant.getSupplyPrice());
                esimProduct.setCurrency(variant.getCurrency());
                esimProduct.setThrottledSpeed(throttledSpeed);
                esimProduct.setPlanType(planType);
                esimProduct.setDataSize(dataSize);
                esimProduct.setMcc(mcc);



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
                esimProduct.setProductName(StringUtils.substringBefore(variant.getVariantName(), "-") + " " + dataSize + " " + esimProduct.getDays() + " " + planType);
                //esimProduct.setProductCountryList(productCountryList);
                esimProductList.add(esimProduct);
            }
            originVariantList.addAll(originProduct.getVariants());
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


        if(!esimProductList.isEmpty()){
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


    public void saveVariantPrice(List<OriginVariantPrice> originVariantPriceList) {
        if(!originVariantPriceList.isEmpty()){
            originVariantMapper.saveVariantPrice(originVariantPriceList);
        }

    }
}
