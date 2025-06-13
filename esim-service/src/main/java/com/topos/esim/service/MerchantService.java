package com.topos.esim.service;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.AbiUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.enums.PayType;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.kms.KmsResponse;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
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
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class MerchantService {

    @Resource
    private MerchantMapper merchantMapper;

    @Resource
    private MerchantKeyMapper merchantKeyMapper;

    @Resource
    private CountryMapper countryMapper;

    @Resource
    private EsimProductMapper esimProductMapper;

    @Resource
    private MerchantProductMapper merchantProductMapper;

    @Resource
    private MerchantPrepayAccountMapper merchantPrepayAccountMapper;


    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private ProductService productService;

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private OrderService orderService;

    @Resource
    private TokenService tokenService;
    @Resource
    private KmsService kmsService;
    @Resource
    private KmsConfig kmsConfig;
    @Resource
    private Web3jClient web3jClient;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;


    public Merchant findMerchantByMerchantId(String merchantId) {
        return merchantMapper.selectByPrimaryKey(merchantId);
    }

    public MerchantPrepayAccount findMerchantPrepayAccount(String merchantId, PayCurrency payCurrency) {
        return merchantPrepayAccountMapper.findMerchantPrepayAccount(merchantId, systemConfig.getNetworkId(), payCurrency);
    }



    public MerchantKey findMerchantKeyByMerchantId(String merchantId) {
        return merchantKeyMapper.findMerchantKeyByMerchantId(merchantId);
    }


    /**
     * 只需列出商户上架商品支持的国家
     * @param merchantId
     * @return
     */
    public List<Country> listCountryByMerchantId(String merchantId) {
        return countryMapper.listCountryByMerchantId(merchantId);
    }

    public int listCountryByMerchantIdCount(String merchantId) {
        return countryMapper.listCountryByMerchantIdCount(merchantId);
    }


    private void loadMerchantProductDetail(MerchantProduct merchantProduct){
        if(merchantProduct!=null){
            EsimProduct esimProduct = productService.findEsimProductByProductId(merchantProduct.getProductId());
            if(esimProduct!=null){
                List<ProductCountry> productCountryList = productService.listProductCountryByProductId(merchantProduct.getProductId());

                esimProduct.setProductCountryList(productCountryList);
                merchantProduct.setEsimProduct(esimProduct);
            }
        }
    }

    public MerchantProduct findMerchantProductDetailByMerchantIdAndProductCode(String merchantId, String productCode) {
        MerchantProduct merchantProduct = merchantProductMapper.findMerchantProductByMerchantIdAndProductCode(merchantId, productCode);
        this.loadMerchantProductDetail(merchantProduct);
        return merchantProduct;
    }

    public List<MerchantProduct> listMerchantProductDetailByMerchantId(String merchantId, int startRowNo, int pageSize) {
        List<MerchantProduct> merchantProductList = merchantProductMapper.listMerchantProductByMerchantId(merchantId, startRowNo, pageSize);
        for (MerchantProduct merchantProduct : merchantProductList) {
            this.loadMerchantProductDetail(merchantProduct);
        }

        return merchantProductList;
    }

    public int listMerchantProductDetailByMerchantIdCount(String merchantId){
        return merchantProductMapper.listMerchantProductByMerchantIdCount(merchantId);
    }

    @Transactional
    public Orders createOrder(String merchantId, String merchantOrderRef, String productCode, PayType payType, PayCurrency payCurrency, String receiveAuthorization, String callBackUrl) {


        //校验，商户是否上架了productCode;
        MerchantProduct merchantProduct = this.findMerchantProductDetailByMerchantIdAndProductCode(merchantId, productCode);
        if(merchantProduct==null){
            log.error("cannot find merchant product:{}",productCode);
            throw new BizException("cannot find merchant product");
        }


        Token token = tokenService.findToken(payCurrency);

        if(token==null){
            log.error("cannot find token for current network: {}", payCurrency);
            throw new BizException("cannot find token for current network");
        }


        BigDecimal totalAmount = BigDecimal.ZERO;


        String fromAddress = null;
        if (payType == PayType.EIP3009) {
            if (StringUtils.isEmpty(receiveAuthorization)) {
                log.error("receive authorization is empty");
                throw new BizException("receive authorization is empty");
            }
            fromAddress = TypeDecoder.decode(receiveAuthorization, Address.class).toString();
        }else{
            //可以支持交易所的预存话费模式
            MerchantPrepayAccount merchantPrepayAccount = findMerchantPrepayAccount(merchantId, payCurrency);
            if(merchantPrepayAccount==null){
                log.error("cannot find merchantId:{} token prepay account:{}", merchantId, payCurrency);
                throw new BizException("merchantPrepayAccount not found");
            }
            fromAddress = merchantPrepayAccount.getPrepayAddress();
        }


        Orders orders = orderService.createOrder(merchantProduct,fromAddress, merchantOrderRef, payCurrency, callBackUrl);

        //这个id用来在ReceiveAuthorization中作为nonce,避免测试时,order表重建后,ID又从1开始,造成重复
        //byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(Long.toHexString(esimOrder.getId())));

        //不要超过byte32
        byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(UUID.randomUUID().toString()));


        //kms账户地址，就是交易所的预存款地址
        byte[] receiveAuthorizationBytes = null;

        //有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
        long now = System.currentTimeMillis();
        long expireTime = now + systemConfig.getOrderSettleExpireInSeconds() * 1000;

        BigInteger tokenAmount = orders.getRetailAmount().movePointRight(token.getDecimals()).toBigInteger();


        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());
        long chainId = network.getChainId();

        String systemKmsAddress = kmsConfig.getKmsAccount(KmsConfig.KmsAccountNames.system.name()).getAddress();

        String systemKmsId = kmsConfig.getKmsAccount(KmsConfig.KmsAccountNames.system.name()).getKeyId();

        //每次都去从合约查询得到
        Optional<byte[]> domainSeparatorOptional = web3jClient.getDomainSeparator(systemConfig.getNetworkId(), token.getContract(), systemKmsAddress);

        if (!domainSeparatorOptional.isPresent()) {
            log.error("domain separator not found, token: {}", token.getContract());
            throw new BizException("cannot get the find token contract domain seperator");
        }
        byte[] domainSeparator = domainSeparatorOptional.get();

        log.debug("domainSeparator: {}", Numeric.toHexString(domainSeparator));


        if (payType == PayType.EIP3009) {
            receiveAuthorizationBytes = Numeric.hexStringToByteArray(receiveAuthorization);
        }else{
            //可以支持交易所的预存话费模式(在app_config中配置一个app)
            receiveAuthorizationBytes = this.getReceiveAuthorization(systemKmsId, fromAddress, network.getTopupContract(), tokenAmount, now, expireTime, nonceBytes, domainSeparator);
        }


        //调用合约
        //链上订单和链下订单，依靠metadata产生关联，这里就用esim_order.id作为metadata
        //todo: create可以用async异步方法(需要yml中配置线程池）
        //todo: 以后可以配置多个system内置钱包，这样就可以并行发送交易上链了（各自查询各自的nonce

        // 在目前,对合约来说,一个订单,要么成功,要么失败,没有子订单的概念,并且,目前服务也只支持一个变体的订单.
        // 如果以后允许一个订单有多个变体,则需要: 1. 简化esim_order,增加esim_order_line表. 2. 不修改合约,这里多次调用合约;同时修改esim_order,/ 或者修改合约,支持子订单
        /*Metadata metadata = new Metadata();
        metadata.setOrderId(orders.getId());
        metadata.setBeneficialAccount(beneficialAccount);*/
        String txHash = reusableStandardCollateralPaymentContract.create(fromAddress, token.getId(), tokenAmount, expireTime, String.valueOf(orders.getId()), receiveAuthorizationBytes);

        orders.setCreateTxHash(txHash);
        orderService.update(orders);

        return orders;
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
                        new Bytes32(Numeric.hexStringToByteArray(systemConfig.getReceiveWithAuthorizationTypeHash())),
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
                systemConfig.getReceiveWithAuthorizationTypeHash(), prepaidAddress, mobileTopupPaymentContract, tokenAmount, now, expireTime, Numeric.toHexString(nonceBytes));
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


    /**
     * 查询商户的订单
     * @param merchantId    商户ID
     * @param merchantOrderRef  商户订单ID
     * @return
     */
    public Orders findOrderByMerchantIdAndMerchantOrderRef(String merchantId, String merchantOrderRef) {
        return  ordersMapper.findOrderByMerchantIdAndMerchantOrderRef(merchantId, merchantOrderRef);
    }

    /**
     * 查询商户的预付费地址的token余额
     * @param merchantId 商户ID
     * @param currency  币种
     * @return
     */
    public String getBalance(String merchantId, PayCurrency currency) {

        MerchantPrepayAccount merchantPrepayAccount = findMerchantPrepayAccount(merchantId, currency);
        if(merchantPrepayAccount==null){
            log.error("cannot find merchantId:{} token prepay account:{}", merchantId, currency);
            throw new BizException("merchantPrepayAccount not found");
        }
        String fromAddress = merchantPrepayAccount.getPrepayAddress();

        Token token = tokenService.findToken(currency);

        if(token==null){
            log.error("cannot find token for current network: {}", currency);
            throw new BizException("cannot find token for current network");
        }

        try {
            BigInteger balance = web3jClient.getERC20Balance(systemConfig.getNetworkId(), token.getContract(), fromAddress);
            log.debug("address: {} {} balance: {}", fromAddress, currency, balance);
            return new BigDecimal(balance).movePointLeft(token.getDecimals()).toString();
        } catch (Exception e) {
            log.error("getERC20Balance error", e);
            throw new BizException("get ERC20Balance error");
        }
    }
}
