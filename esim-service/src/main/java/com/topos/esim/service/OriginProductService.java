package com.topos.esim.service;


import cn.hutool.core.lang.UUID;
import com.topos.esim.common.CurrencyConverter;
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


        List<EsimProduct> esimProductList = new ArrayList<>();

        for(OriginProduct originProduct : originProductList){
            originProduct.getOriginProductAttributes().forEach(originProductAttribute -> {
                originProductAttribute.setProductCode(originProduct.getProductCode());
            });
            originProductAttributeList.addAll(originProduct.getOriginProductAttributes());

            String planType = "";
            String countryCode = "";
            String dataSize = "0";
            String mcc = "";
            String throttledSpeed = "";

            for (OriginProductParameter originProductParameter : originProduct.getOriginProductParameters()) {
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

            throttledSpeed = StringUtils.substringBetween(websiteDescription, "throttled into", "kbps").trim() + "kbps";



            String[] countryCodeList = countryCode.split(";");
            List<Country> countryList = countryMapper.listCountryByCountryCode(countryCodeList);

            List<ProductCountry> productCountryList = new ArrayList<>();


            for(Country country : countryList){
                ProductCountry productCountry = new ProductCountry();
                productCountry.setProductType("esim");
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

                            String[] dataGroup = eachCountryDesc.split("，");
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
                            }
                            break;
                        }
                    }

                }

                productCountryList.add(productCountry);
            }



            originProductParameterList.addAll(originProduct.getOriginProductParameters());

            for (OriginVariant variant : originProduct.getOriginVariants()) {
                EsimProduct esimProduct = new EsimProduct();


                esimProduct.setProductCode(UUID.randomUUID().toString());
                //区域（国家名称）+ dataSize + days + PlanType

                esimProduct.setProductName(StringUtils.substringBefore(variant.getVariantName(), "-"));
                esimProduct.setSupplierId(systemConfig.getSupplierId());
                esimProduct.setOriginVariantCode(variant.getVariantCode());
                esimProduct.setProductCode(UUID.randomUUID().toString());
                esimProduct.setSupplyPrice(variant.getSupplyPrice());
                esimProduct.setCurrency(variant.getCurrency());
                esimProduct.setThrottledSpeed(throttledSpeed);
                esimProduct.setPlanType(planType);
                esimProduct.setDataSize(dataSize);
                esimProduct.setMcc(mcc);



                originProduct.setOffShelve(originProduct.getOffShelve());
                variant.setProductCode(originProduct.getProductCode());
                for (OriginVariantAttribute originVariantAttribute : variant.getOriginVariantAttributes()) {
                    originVariantAttribute.setVariantCode(variant.getVariantCode());
                    if ("billing_period".equals(originVariantAttribute.getCode())) {
                        esimProduct.setDays(Integer.parseInt(originVariantAttribute.getValue()));
                    }

                }

                originVariantAttributeList.addAll(variant.getOriginVariantAttributes());

                //解析后的商品
                esimProduct.setProductCountryList(productCountryList);
                esimProductList.add(esimProduct);
            }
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


        if(!esimProductList.isEmpty()){
            productService.saveProduct(esimProductList);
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
