package com.topos.esim.api.controller.manage;

import com.topos.esim.api.request.ApiUser;
import com.topos.esim.api.request.manage.*;
import com.topos.esim.api.response.BaseResp;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.MerchantPrepayAccount;
import com.topos.esim.dao.mapper.EsimProductMapper;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.OriginProductService;
import com.topos.esim.service.SupplierService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.response.WalletBalance;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/esim/manage")
@Slf4j
public class ManageController {

    @Resource
    private MerchantService merchantService;

    @Resource
    private SupplierService supplierService;

    @Resource
    private EsimProductMapper esimProductMapper;

    @Resource
    private SystemConfig systemConfig;


    @Resource
    private OriginProductService originProductService;

    @Resource
    private OpenApiService openApiService;

    @Operation(summary = "初始化供应商", description = "初始化供应商，并且返回esim提供给供应商回答访问得accessID / accessKey")
    @PostMapping("/initSupplier")
    @ApiUser(target = "manager")
    public BaseResp<InitSupplierResponse> initSupplier(@Validated @RequestBody InitSupplierRequest request) throws Exception {
        String encryptedAccessKey = CipherUtils.encryptByDES(request.getAccessKey(), systemConfig.getDesPassword());

        String callbackAccessId = request.getCallbackAccessId();
        String callbackAccessKey = request.getCallbackAccessKey();
        if(StringUtils.isEmpty(callbackAccessId) || StringUtils.isEmpty(callbackAccessKey)) {
            callbackAccessId = UUID.randomUUID().toString();
            callbackAccessKey = UUID.randomUUID().toString();
        }
        String encryptedCallbackAccessKey  = CipherUtils.encryptByDES(callbackAccessKey, systemConfig.getDesPassword());

        supplierService.initSupplier(request.getSupplierName(), request.getAccessUrl(), request.getAccessId(), encryptedAccessKey, callbackAccessId, encryptedCallbackAccessKey, request.getProductType());

        InitSupplierResponse response = new InitSupplierResponse();
        response.setSupplierName(request.getSupplierName());
        response.setCallbackAccessId(callbackAccessId);
        response.setCallbackAccessKey(callbackAccessKey);

        BaseResp<InitSupplierResponse> baseResp = new BaseResp<>();
        baseResp.setData(response);
        return baseResp;
    }

    @Operation(summary = "同步供应商的产品信息", description = "只是同步供应商给eSIM上架的产品和变体信息")
    @PostMapping("/syncSupplierData")
    @ApiUser(target = "manager")
    public BaseResp<Void> syncSupplierData() throws Exception {

        originProductService.syncData();
        return new BaseResp<Void>();
    }


    @Operation(summary = "查询eSIM在供应商的预存款余额", description = "查询eSIM在供应商的预存款余额")
    @PostMapping("/getWalletBalance")
    @ApiUser(target = "manager")
    public BaseResp<BigDecimal> getWalletBalance() {

        WalletBalance walletBalance = openApiService.getWalletBalance();
        if(walletBalance != null) {
            BaseResp<BigDecimal> baseResp = new BaseResp<>();
            baseResp.setData(walletBalance.getWallet_balance());
            return baseResp;
        }else{
            throw new BizException("Failed to get wallet balance");
        }
    }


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
    public BaseResp<Void> setMerchantKey(@Validated @RequestBody SetMerchantKeyRequest request)  {
        try {
            merchantService.setMerchantKey(request.getMerchantId(), request.getMerchantPublicKey(), CipherUtils.encryptByDES(request.getEsimPrivateKey(), systemConfig.getDesPassword()));
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BizException("set merchant key error");
        }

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
