package com.topos.esim.service;


import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.AbiUtils;
import com.topos.esim.common.EthersUtils;
import com.topos.esim.common.HmacUtil;
import com.topos.esim.common.SysConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.common.pojo.PurchaseVariant;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.CountryMapper;
import com.topos.esim.dao.mapper.EsimOrderMapper;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.kms.KmsResponse;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.abi.TypeDecoder;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.*;

@Slf4j
@Service
public class EsimService {

    @Resource
    private CountryMapper countryMapper;

    @Resource
    private EsimOrderMapper esimOrderMapper;

    @Resource
    private ProductService productService;
    @Autowired
    private EsimOrderService esimOrderService;


    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Autowired
    private SysConfig sysConfig;
    @Resource
    private Web3jClient web3jClient;


    @Resource
    private KmsService kmsService;

    @Resource
    private KmsConfig kmsConfig;

    public List<Country> listCountry() {
        return countryMapper.listAll();
    }


    public EsimOrder findOrderByNonce(String apiKey, String nonce) {
        return esimOrderMapper.findByNonce(apiKey, nonce);
    }

    @Transactional
    public Long createOrder(String countryIso, String beneficialAccount, PurchaseVariant purchaseVariant, String receiveAuthorization, Map<String, String> headers, AppConfig appConfig) {
        boolean isFromTopWallet = "TopWallet".equalsIgnoreCase(appConfig.getAppName());

        String currency = "USD";
        BigDecimal totalAmount = BigDecimal.ZERO;

        Variant variant = productService.findByVariantCode(purchaseVariant.getVariant_code());
        if (variant == null) {
            throw new BizException("variant not found, code: " + purchaseVariant.getVariant_code());
        }
        variant.setField("qty", purchaseVariant.getQuantity());

        String fromAddress = null;
        if (isFromTopWallet) {
            if (StringUtils.isEmpty(receiveAuthorization)) {
                log.error("receive authorization is empty");
                throw new BizException("receive authorization is empty");
            }
            fromAddress = TypeDecoder.decode(receiveAuthorization, Address.class).toString();
            beneficialAccount = fromAddress;
            /*if(!fromAddress.equalsIgnoreCase(beneficialAccount)) {
                log.warn("dest user address is different from original user address");
            }*/
        }else{
            //可以支持交易所的预存话费模式(在app_config中配置一个app)
            fromAddress = appConfig.getPrepaidAddress();
        }


        EsimOrder esimOrder = esimOrderService.createOrder(headers.get("api-key"), headers.get("nonce"), countryIso, fromAddress, beneficialAccount, variant, currency);

        //这个id用来在ReceiveAuthorization中作为nonce,避免测试时,order表重建后,ID又从1开始,造成重复
        //byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(Long.toHexString(esimOrder.getId())));

        //不要超过byte32
        byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(UUID.randomUUID().toString()));


        //kms账户地址，就是交易所的预存款地址
        byte[] receiveAuthorizationBytes = null;

        //有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
        long now = System.currentTimeMillis();
        long expireTime = now + sysConfig.getExpireIn() * 1000;

        BigInteger tokenAmount = variant.getSupplyPrice().multiply(new BigDecimal(purchaseVariant.getQuantity())).movePointRight(6).toBigInteger();


        Network network = web3jClient.getNetworkMap().get(sysConfig.getChainNetworkId());
        long chainId = network.getChainId();

        String systemKmsAddress = kmsConfig.getKmsAccount(KmsConfig.KmsAccountNames.system.name()).getAddress();

        //每次都去从合约查询得到
        Optional<byte[]> domainSeparatorOptional = web3jClient.getDomainSeparator(sysConfig.getChainNetworkId(), network.getUsdtContract(), systemKmsAddress);

        if (!domainSeparatorOptional.isPresent()) {
            throw new BizException("cannot get the USDT contract domain seperator");
        }
        byte[] domainSeparator = domainSeparatorOptional.get();

        log.debug("domainSeparator: {}", Numeric.toHexString(domainSeparator));
        log.debug("isFromTopWallet: {}", isFromTopWallet);

        if (isFromTopWallet) {
            receiveAuthorizationBytes = Numeric.hexStringToByteArray(receiveAuthorization);
        }else{
            //可以支持交易所的预存话费模式(在app_config中配置一个app)
            receiveAuthorizationBytes = this.getReceiveAuthorization(appConfig.getKmsKeyId(), appConfig.getPrepaidAddress(), network.getTopupContract(), tokenAmount, now, expireTime, nonceBytes, domainSeparator);
        }


        //调用合约
        //链上订单和链下订单，依靠metadata产生关联，这里就用esim_order.id作为metadata
        //todo: create可以用async异步方法(需要yml中配置线程池）
        //todo: 以后可以配置多个system内置钱包，这样就可以并行发送交易上链了（各自查询各自的nonce

        // 在目前,对合约来说,一个订单,要么成功,要么失败,没有子订单的概念,并且,目前服务也只支持一个变体的订单.
        // 如果以后允许一个订单有多个变体,则需要: 1. 简化esim_order,增加esim_order_line表. 2. 不修改合约,这里多次调用合约;同时修改esim_order,/ 或者修改合约,支持子订单
        Metadata metadata = new Metadata();
        metadata.setOrderId(esimOrder.getId());
        metadata.setBeneficialAccount(beneficialAccount);
        String txHash = reusableStandardCollateralPaymentContract.create(fromAddress, sysConfig.getTokenType(), tokenAmount, expireTime, JSON.toJSONString(metadata), receiveAuthorizationBytes);

        esimOrder.setCreateTxHash(txHash);
        esimOrderService.update(esimOrder);

        return esimOrder.getId();
    }


    /**
     *
     * @param prepaidAddress 付款账户
     * @param mobileTopupPaymentContract 收款账户
     * @param tokenAmount   收款的USDT数量（精确到小数点6位）
     * @param now           有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
     * @param expireTime    有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
     * @param nonceBytes    对于FROM来说，必须是唯一。Topup系统中，可以用orderId
     * @param domainSeparatorHex    USDT合约的DOMAIN_SEPARATOR()方法返回值
     * @return
     */
    private byte[] getReceiveAuthorization(String kmsKeyId, String prepaidAddress, String mobileTopupPaymentContract, BigInteger tokenAmount, long now, long expireTime, byte[] nonceBytes, byte[] domainSeparatorHex) {

        String abiEncoded =
                AbiUtils.encode(
                        new Bytes32(Numeric.hexStringToByteArray(sysConfig.getReceiveWithAuthorizationTypeHash())),
                        new Address(prepaidAddress),
                        new Address(mobileTopupPaymentContract),
                        new Uint256(tokenAmount),
                        new Uint256(now),
                        new Uint256(expireTime),
                        new Bytes32(nonceBytes));

        String hash = Hash.sha3(abiEncoded);
        byte[] hashBytes = Numeric.hexStringToByteArray(hash);


        log.debug("step1: abiEncoded sha3 hash：{}", hash);

        log.debug("step1: abiEncoded parameters: ReceiveWithAuthorizationTypeHash：{}, from:{}, to:{}, value:{}, validAfter:{}, validBefor:{}, nonce:{}",
                sysConfig.getReceiveWithAuthorizationTypeHash(), prepaidAddress, mobileTopupPaymentContract, tokenAmount, now, expireTime, Numeric.toHexString(nonceBytes));
        String abiEncodePacked =
                AbiUtils.encodePacked(
                        new Utf8String("\u0019\u0001"),
                        new Bytes32(domainSeparatorHex),
                        new Bytes32(hashBytes));
        String packedHash = Hash.sha3(abiEncodePacked);

        log.debug("step2: abiEncodePacked sha3 hash：{}", packedHash);
        log.debug("step2: abiEncodePacked parameters: sig:{}, domainSeparatorHex：{}",  Numeric.toHexString( new Utf8String("\u0019\u0001").getValue().getBytes(StandardCharsets.UTF_8)), Numeric.toHexString(domainSeparatorHex));

        log.debug("请求KMS签名receiveAuthorization交易, keyID:{}", kmsKeyId);

        KmsResponse kmsResponse = kmsService.signRequest(kmsKeyId, packedHash);

        if(kmsResponse.getStatus() != KmsResponse.Status.SUCCESS ){
            throw new BizException("KMS sign request error");
        }
        String sign = kmsResponse.getSignature();

        Sign.SignatureData signatureData = null;
        try {
            signatureData = Sign.signatureDataFromHex(sign);
        } catch (SignatureException e) {
            log.error("recover signature data error", e);
            throw new BizException("recover signature data error");
        }

        int v = new BigInteger(1, signatureData.getV()).intValue();
        byte[] r = signatureData.getR();
        byte[] s = signatureData.getS();

        String receiveWithAuthorizationCallData = "0x" +
                AbiUtils.encode(
                        new Address(prepaidAddress),
                        new Address(mobileTopupPaymentContract),
                        new Uint256(tokenAmount),
                        new Uint256(now),
                        new Uint256(expireTime),
                        new Bytes32(nonceBytes),
                        new Uint8(v),
                        new Bytes32(r),
                        new Bytes32(s));

        log.debug("getReceiveAuthorization, input parameters prepaidAddress={}, mobileTopupPaymentContract={}, amount={}, now={}, expireTime={}, nonceBytes={}, v={}, r={}, s={}, domainSeparatorHex={}, result={}",
                prepaidAddress, mobileTopupPaymentContract, tokenAmount.toString(), now, expireTime, Numeric.toHexString(nonceBytes), v, Numeric.toHexString(r), Numeric.toHexString(s), Numeric.toHexString(domainSeparatorHex), receiveWithAuthorizationCallData);

        return Numeric.hexStringToByteArray(receiveWithAuthorizationCallData);

    }

    /*@Transactional
    public Long createOrder(String userAddress, String countryIso, List<PurchaseVariant> purchaseVariantList, String receiveAuthorization, Map<String, String> headers, AppConfig appConfig) {

        boolean isFromTopWallet = "TopWallet".equalsIgnoreCase(appConfig.getAppName());

        String currency = "USD";
        BigDecimal totalAmount = BigDecimal.ZERO;

        List<Variant> variantList = new ArrayList<>();

        for (PurchaseVariant purchaseVariant : purchaseVariantList) {
            Variant variant = productService.findByVariantCode(purchaseVariant.getVariant_code());
            if (variant == null) {
                throw new BizException("variant not found, code: " + purchaseVariant.getVariant_code());
            }
            currency = variant.getCurrency();
            totalAmount = totalAmount.add(variant.getSupplyPrice().multiply(new BigDecimal(purchaseVariant.getQuantity())));
            variant.setField("qty", purchaseVariant.getQuantity());
            variantList.add(variant);
        }

        EsimOrder esimOrder = esimOrderService.createOrder(headers.get("api-key"), headers.get("nonce"), userAddress, countryIso, variantList, totalAmount, currency);

        //这个用来在ReceiveAuthorization中作为nonce
        byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(Long.toHexString(esimOrder.getId())));


        //kms账户地址，就是交易所的预存款地址
        byte[] receiveAuthorizationBytes = null;

        //有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
        long now = System.currentTimeMillis();
        long expireTime = now + sysConfig.getExpireIn() * 1000;

        BigInteger tokenAmount = totalAmount.movePointRight(6).toBigInteger();


        Network network = web3jClient.getNetworkMap().get(sysConfig.getChainNetworkId());
        long chainId = network.getChainId();

        String systemKmsAddress = kmsConfig.getKmsAccount(KmsConfig.KmsAccountNames.system.name()).getAddress();

        //每次都去从合约查询得到
        Optional<byte[]> domainSeparatorOptional = web3jClient.getDomainSeparator(sysConfig.getChainNetworkId(), network.getUsdtContract(), systemKmsAddress);

        if (!domainSeparatorOptional.isPresent()) {
            throw new BizException("cannot get the USDT contract domain seperator");
        }
        byte[] domainSeparator = domainSeparatorOptional.get();

        if (isFromTopWallet) {
            if (StringUtils.isEmpty(receiveAuthorization)) {
                log.error("receive authorization is empty");
                throw new BizException("receive authorization is empty");
            }
            receiveAuthorizationBytes = Numeric.hexStringToByteArray(receiveAuthorization);
        }


        //调用合约
        //链上订单和链下订单，依靠metadata产生关联，这里就用esim_order.id作为metadata
        //todo: create可以用async异步方法(需要yml中配置线程池）
        //todo: 以后可以配置多个system内置钱包，这样就可以并行发送交易上链了（各自查询各自的nonce

        // 在目前,对合约来说,一个订单,要么成功,要么失败,没有子订单的概念,并且,目前服务也只支持一个变体的订单.
        // 如果以后允许一个订单有多个变体,则需要: 1. 简化esim_order,增加esim_order_line表. 2. 不修改合约,这里多次调用合约;同时修改esim_order,/ 或者修改合约,支持子订单
        String txHash = reusableStandardCollateralPaymentContract.create(userAddress, sysConfig.getTokenType(), tokenAmount, expireTime, String.valueOf(esimOrder.getId()), receiveAuthorizationBytes);

        esimOrder.setCreateTxHash(txHash);
        esimOrderService.update(esimOrder);

        return esimOrder.getId();
    }*/


    public String getUSDTBalance(String address) {
        Network network = web3jClient.getNetworkMap().get(sysConfig.getChainNetworkId());
        try {
            BigInteger balance = web3jClient.getERC20Balance(sysConfig.getChainNetworkId(), network.getUsdtContract(), address);
            log.error("getERC20Balance result: {}", balance);
            return new BigDecimal(balance).movePointLeft(6).toString();
        } catch (Exception e) {
            log.error("getERC20Balance error", e);
            throw new BizException("get ERC20Balance error");
        }

    }


}

