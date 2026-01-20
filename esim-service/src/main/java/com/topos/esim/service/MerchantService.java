package com.topos.esim.service;

import com.topos.esim.common.AbiUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.common.enums.PayType;
import com.topos.esim.common.exception.*;
import com.topos.esim.dao.entity.*;
import com.topos.esim.dao.mapper.*;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.kms.KmsResponse;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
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
import javax.validation.constraints.NotBlank;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SignatureException;
import java.util.*;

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
    private Web3jClient web3jClient;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private ChainTransactionService chainTransactionService;


    public Merchant findMerchantByMerchantId(String merchantId) {
        return merchantMapper.selectByPrimaryKey(merchantId);
    }

    public MerchantPrepayAccount checkMerchantPrepayAccount(String merchantId, PayCurrency payCurrency) {
        MerchantPrepayAccount merchantPrepayAccount = merchantPrepayAccountMapper.findMerchantPrepayAccount(merchantId, systemConfig.getNetworkId(), payCurrency);
        if(merchantPrepayAccount == null) {
            log.error("merchant prepay account not found, merchantId:{}, currency:{}", merchantId, payCurrency);
            throw new MerchantPrepayAccountNotFound();
        }
        return merchantPrepayAccount;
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
            EsimProduct esimProduct = productService.findEsimProductByProductCode(merchantProduct.getProductCode());
            if(esimProduct!=null){
                List<ProductCountry> productCountryList = productService.listProductCountryByOriginProductCode(esimProduct.getOriginProductCode());

                esimProduct.setProductCountryList(productCountryList);
                merchantProduct.setEsimProduct(esimProduct);
            }else{
                log.error("商户商品对应的供应商商品没有找到, merchantId:{}, productCode{}", merchantProduct.getMerchantId(), merchantProduct.getProductCode());
                throw new ProductNotFound();
            }
        }
    }

    public MerchantProduct checkMerchantProductDetailByMerchantIdAndProductCode(String merchantId, String productCode) {
        MerchantProduct merchantProduct = merchantProductMapper.findMerchantProductByMerchantIdAndProductCode(merchantId, productCode);
        if(merchantProduct == null) {
            throw new ProductNotFound();
        }
        this.loadMerchantProductDetail(merchantProduct);
        return merchantProduct;
    }

    public List<RichMerchantProduct> listRichMerchantProductDetailByMerchantIdBest(String merchantId, String countryCode, int startRowNo, int pageSize) {
        List<RichMerchantProduct> merchantProductList = merchantProductMapper.listRichMerchantProductByMerchantIdBest(merchantId, countryCode, startRowNo, pageSize);
        return merchantProductList;
    }

    public List<RichMerchantProduct> listRichMerchantProductDetailByMerchantIdBetter(String merchantId, String countryCode, int startRowNo, int pageSize) {
        List<RichMerchantProduct> merchantProductList = merchantProductMapper.listRichMerchantProductByMerchantIdBetter(merchantId, countryCode, startRowNo, pageSize);
        return merchantProductList;
    }

/*
    public List<MerchantProduct> listMerchantProductDetailByMerchantId(String merchantId, String countryCode, int startRowNo, int pageSize) {
        List<MerchantProduct> merchantProductList = merchantProductMapper.listMerchantProductByMerchantId(merchantId, countryCode, startRowNo, pageSize);
        for (MerchantProduct merchantProduct : merchantProductList) {
            this.loadMerchantProductDetail(merchantProduct);
        }

        return merchantProductList;
    }
*/


    public int listMerchantProductDetailByMerchantIdCount(String merchantId, String countryCode){
        return merchantProductMapper.listMerchantProductByMerchantIdCount(merchantId, countryCode);
    }

    public List<Map<String, Object>> listMerchantProductSummaryByMerchantId(String merchantId) {
        return merchantProductMapper.listMerchantProductSummaryByMerchantId(merchantId);
    }



    @Transactional
    public Orders createOrder(String merchantId, String merchantOrderRef, String productCode, PayType payType, PayCurrency payCurrency, String receiveAuthorization, String callBackUrl) {

        //校验，商户是否上架了productCode;
        MerchantProduct merchantProduct = this.checkMerchantProductDetailByMerchantIdAndProductCode(merchantId, productCode);

        /*if(merchantProduct.getEsimProduct()==null){
            throw new ProductNotFound();
        }*/

        Orders  merchantOrder = orderService.findByMerchantIdAndMerchantOrderRef(merchantId, merchantOrderRef);
        if(merchantOrder!=null){
            log.error("merchant order ref exist");
            throw new MerchantOrderExist();
        }

        /*else if(!merchantProduct.getEsimProduct().getCurrency().equals(payCurrency.name())){
            throw new PayCurrencyNotMatchWithProduct();
        }*/

        String fromAddress = null;
        String merchantMmsKeyId = null;
        if (payType == PayType.EIP3009) {
            if (StringUtils.isEmpty(receiveAuthorization)) {
                log.error("receive authorization is empty");
                throw new BizException("receive authorization is empty");
            }
            fromAddress = TypeDecoder.decode(receiveAuthorization, Address.class).toString();
        }else{
            //可以支持交易所的预存话费模式
            MerchantPrepayAccount merchantPrepayAccount = checkMerchantPrepayAccount(merchantId, payCurrency);
            fromAddress = merchantPrepayAccount.getPrepayAddress();
            merchantMmsKeyId = merchantPrepayAccount.getKmsKeyId();
        }

        Token token = tokenService.checkToken(payCurrency);

        BigDecimal balance = getBalance(token, fromAddress);
        if(merchantProduct.getRetailPrice().compareTo(balance) > 0){
            throw new InsufficientBalance();
        }


        //零售价格低过供应商价格
        if(merchantProduct.getRetailPrice().compareTo(merchantProduct.getEsimProduct().getSupplyPrice()) < 0){
            throw new LowRetailPrice();
        }

        Orders orders = orderService.createOrder(merchantProduct,fromAddress, merchantOrderRef, payCurrency, callBackUrl);

        log.debug("create a new merchant order id:{}", orders.getId());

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


        //每次都去从合约查询得到
        Optional<byte[]> domainSeparatorOptional = web3jClient.getDomainSeparator(systemConfig.getNetworkId(), token.getContract());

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
            log.debug("get receive authorization for merchant, merchantKmsKeyId: {}, fromAddress:{}", merchantMmsKeyId, fromAddress);
            receiveAuthorizationBytes = this.getReceiveAuthorization(merchantMmsKeyId, fromAddress, network.getTopupContract(), tokenAmount, now, expireTime, nonceBytes, domainSeparator);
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
        String txHash = reusableStandardCollateralPaymentContract.create(fromAddress, token.getId(), tokenAmount, expireTime, orders.getOrderRef(), receiveAuthorizationBytes);

        orders.setCreateTxHash(txHash);
        orderService.update(orders);

        chainTransactionService.insertTransaction(network.getTopupContract(), "create", txHash);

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
    private byte[] getReceiveAuthorization(String merchantMmsKeyId, String prepaidAddress, String mobileTopupPaymentContract, BigInteger tokenAmount, long now, long expireTime, byte[] nonceBytes, byte[] domainSeparatorHex) {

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

        log.debug("请求KMS签名receiveAuthorization交易, keyID:{}", merchantMmsKeyId);

        KmsResponse kmsResponse = kmsService.signRequest(merchantMmsKeyId, packedHash);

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

        Token token = tokenService.checkToken(currency);

        MerchantPrepayAccount merchantPrepayAccount = checkMerchantPrepayAccount(merchantId, currency);
        String fromAddress = merchantPrepayAccount.getPrepayAddress();

        return getBalance(token, fromAddress).toString();
    }


    public BigDecimal getBalance(Token token, String fromAddress) {
        try {

            log.debug("getBalance Token: {} address: {}", token.getName(), fromAddress);
            BigInteger balance = web3jClient.getERC20Balance(systemConfig.getNetworkId(), org.web3j.crypto.Keys.toChecksumAddress(token.getContract()), org.web3j.crypto.Keys.toChecksumAddress(fromAddress));
            log.debug("getBalance balance: {}", balance);
            return new BigDecimal(balance).movePointLeft(token.getDecimals());
        } catch (Exception e) {
            log.error("getERC20Balance error", e);
            throw new BizException("get ERC20Balance error");
        }
    }

    @Transactional
    public void initMerchant(String merchantId, String merchantName, String email, String phone, String description) {

        if(this.findMerchantKeyByMerchantId(merchantId) != null) {
            throw new BizException("merchant already exists");
        }


        Merchant merchant = new Merchant();
        merchant.setMerchantId(merchantId);
        merchant.setMerchantName(merchantName);
        merchant.setEmail(email);
        merchant.setPhone(phone);
        merchant.setDescription(description);
        merchant.setEnable(true);
        merchantMapper.insert(merchant);

    }


    @Transactional
    public void setMerchantKey(String merchantId, String merchantPublicKey, String esimPrivateKey)  {
        if(this.findMerchantKeyByMerchantId(merchantId) != null) {
            throw new BizException("merchant key already exists");
        }
        MerchantKey merchantKey = new MerchantKey();
        merchantKey.setMerchantId(merchantId);
        merchantKey.setMerchantPublicKey(merchantPublicKey);
        merchantKey.setEsimPrivateKey(esimPrivateKey);

        merchantKeyMapper.insert(merchantKey);

    }

    @Transactional
    public void setMerchantPrepayAccount(List<MerchantPrepayAccount> merchantPrepayAccountList) {
        for(MerchantPrepayAccount merchantPrepayAccount : merchantPrepayAccountList) {
            this.setMerchantPrepayAccount(merchantPrepayAccount);
        }
    }
    @Transactional
    public void setMerchantPrepayAccount(MerchantPrepayAccount merchantPrepayAccount) {
        MerchantPrepayAccount prepayAccount = merchantPrepayAccountMapper.findMerchantPrepayAccountByTokenId(merchantPrepayAccount.getMerchantId(), merchantPrepayAccount.getTokenId());

        if(prepayAccount!=null){
            throw new BizException("token prepay account already exists");
        }

        merchantPrepayAccountMapper.insert(merchantPrepayAccount);
    }

    @Transactional
    public void putOnMerchantProduct(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("file cannot empty");
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(file.getInputStream()));
        } catch (IOException e) {
            throw new BizException("read uploaded file error");
        }
        Iterable<CSVRecord> records = null;
        try {
            records = CSVFormat.RFC4180.builder()
                        .setHeader()    //Header auto detection
                        .setSkipHeaderRecord(true)
                        .get()          //.build()
                        .parse(reader);
        } catch (IOException e) {
            throw new BizException("parse uploaded file error");
        }


        boolean isFirstLine = true;
        String firstMerchantId = null;

        List<MerchantProduct> merchantProductList = new ArrayList<>();
        for (CSVRecord record : records) {
            String merchantId = record.get("merchant id");
            String productCode = record.get("product code");
            String retailPrice = record.get("retail price");
            String offShelve = record.get("off shelve");

            if(StringUtils.isAllEmpty(merchantId,productCode,retailPrice,offShelve)){
                continue;
            }

            if(isFirstLine){
                isFirstLine = false;
                firstMerchantId = merchantId;
            }

            if(StringUtils.isEmpty(firstMerchantId)){
                log.error("第一行没有商户ID");
                throw new BizException("第一行没有商户ID");
            }


            if(StringUtils.isNotEmpty(merchantId) && !StringUtils.equalsIgnoreCase(firstMerchantId, merchantId)){
                log.error("一次上架只能为一个商户服务");
                throw new BizException("一次上架只能为一个商户服务");
            }

            log.debug("read from CSV file, merchantId:{}, productCode:{}, retailPrice:{}, offShelve:{}", merchantId, productCode, retailPrice, offShelve);

            MerchantProduct merchantProduct = new MerchantProduct();
            merchantProduct.setMerchantId(firstMerchantId);
            merchantProduct.setProductCode(productCode);
            merchantProduct.setProductType("esim");
            merchantProduct.setRetailPrice(StringUtils.isEmpty(retailPrice)? BigDecimal.ZERO : new BigDecimal(retailPrice));
            merchantProduct.setOffShelve(!offShelve.equalsIgnoreCase("FALSE")); //取反，只有FALSE才会是上架，其他的都是下架

            if(!merchantProduct.getOffShelve() && merchantProduct.getRetailPrice().compareTo(BigDecimal.ZERO)<=0){
                log.error("上架商品价格错误：{}", merchantProduct.getRetailPrice());
                throw new BizException("上架商品价格错误");
            }

            merchantProductList.add(merchantProduct);
        }

        this.putOnMerchantProduct(firstMerchantId, merchantProductList);
    }


    @Transactional
    public void putOnMerchantProduct(String merchantId, List<MerchantProduct> merchantProductList) {
        merchantProductMapper.updateOffShelveByMerchantId(merchantId, true);
        merchantProductMapper.putOnMerchantProduct(merchantProductList);
    }


}
