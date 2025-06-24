package com.topos.esim.api.controller.manage;

import com.topos.esim.api.request.ApiUser;
import com.topos.esim.api.request.manage.InitMerchantRequest;
import com.topos.esim.api.request.manage.MerchantPrepayAccountRequest;
import com.topos.esim.api.request.manage.SetMerchantKeyRequest;
import com.topos.esim.api.request.manage.SetMerchantPrepayAccountRequest;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.MerchantPrepayAccount;
import com.topos.esim.dao.mapper.EsimProductMapper;
import com.topos.esim.service.MerchantService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/esim/manage")
@Slf4j
public class ManageController {

    @Resource
    private MerchantService merchantService;
    @Autowired
    private EsimProductMapper esimProductMapper;


    @Operation(summary = "初始化商户", description = "初始商户信息")
    @PostMapping("/initMerchant")
    @ApiUser(target = "manager")
    public BaseResp<Void> initMerchant(@Validated @RequestBody InitMerchantRequest request) {

        merchantService.initMerchant(request.getMerchantId(), request.getMerchantName(), request.getEmail(), request.getPhone(), request.getDescription());

        return new BaseResp<Void>();
    }

    @Operation(summary = "设置商户相关密钥", description = "设置商户相关密钥")
    @PostMapping("/setMerchantKey")
    @ApiUser(target = "manager")
    public BaseResp<Void> setMerchantKey(@Validated @RequestBody SetMerchantKeyRequest request) {

        merchantService.setMerchantKey(request.getMerchantId(), request.getMerchantPublicKey(), request.getEsimPrivateKey());

        return new BaseResp<Void>();
    }

    @Operation(summary = "设置商户预付费账户", description = "此功能只针对预付费商户")
    @PostMapping("/setMerchantPrepayAccount")
    @ApiUser(target = "manager")
    public BaseResp<Void> setMerchantPrepayAccount(@Validated @RequestBody List<MerchantPrepayAccountRequest> request) {

        List<MerchantPrepayAccount> merchantPrepayAccountList = new ArrayList<>();


        for (MerchantPrepayAccountRequest prepayAccountRequest : request) {
            MerchantPrepayAccount merchantPrepayAccount = new MerchantPrepayAccount();
            merchantPrepayAccount.setMerchantId(prepayAccountRequest.getMerchantId());
            merchantPrepayAccount.setKmsKeyId(prepayAccountRequest.getKmsKeyId());
            merchantPrepayAccount.setTokenId(prepayAccountRequest.getTokenId());
            merchantPrepayAccount.setPrepayAddress(prepayAccountRequest.getPrepayAddress());
            merchantPrepayAccountList.add(merchantPrepayAccount);
        }


        merchantService.setMerchantPrepayAccount(merchantPrepayAccountList);

        return new BaseResp<Void>();
    }


    @Operation(summary = "上架商品", description = "为商户上架商品")
    @PostMapping("/putOnMerchantProduct")
    @ApiUser(target = "manager")
    public BaseResp<Void> putOnMerchantProduct(@RequestParam("file") MultipartFile file) {
        merchantService.putOnMerchantProduct(file);
        return new BaseResp<Void>();
    }


    @Operation(summary = "导出上架的库存商品", description = "导出上架的库存商品，作为商户上架商品的模板文件")
    @GetMapping("/exportEsimProduct")
    @ApiUser(target = "manager")
    public void exportEsimProduct(HttpServletResponse response) {
        List<EsimProduct> esimProductList = esimProductMapper.listByOffShelve(false);

        try {
            ///设置文件名和文件类型

            response.setHeader("content-Disposition", "attachment; filename=\"esim_product.csv\"");
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setContentType("text/csv;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");

            PrintWriter writer = response.getWriter();

            CSVPrinter csvPrinter = new CSVPrinter(writer,
                    CSVFormat
                            .DEFAULT
                            .builder()
                            .setHeader("merchant id", "variant code", "product code", "product name", "plan type", "data size", "days", "throttled speed", "supply price", "retail price",  "off shelve")
                            .get());

            for (EsimProduct esimProduct : esimProductList) {
                csvPrinter.printRecord("", esimProduct.getOriginVariantCode(), esimProduct.getProductCode(), esimProduct.getProductName(),
                        esimProduct.getPlanType(), esimProduct.getDataSize(), esimProduct.getDays(), esimProduct.getThrottledSpeed(),
                        esimProduct.getSupplyPrice(), "", esimProduct.getOffShelve());
            }
            csvPrinter.flush();

            writer.flush();
        }catch (Exception e){
            log.error(e.getMessage());
            throw new BizException("export esim product error");
        }
    }
}
