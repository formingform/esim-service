package com.topos.esim.service.chain.impl;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.KmsAccount;
import com.topos.esim.dao.entity.Network;
import com.topos.esim.service.KmsAccountService;
import com.topos.esim.service.WalletTransactionService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import com.topos.esim.service.chain.UnsignedTransaction;
import com.topos.esim.service.chain.event.ContractOrderCanceled;
import com.topos.esim.service.chain.event.ContractOrderCompleted;
import com.topos.esim.service.chain.event.ContractOrderCreated;
import com.topos.esim.service.chain.util.TransactionHelper;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.chain.wrapper.EIP3009;
import com.topos.esim.service.chain.wrapper.ReusableStandardCollateralPaymentV1;
import com.topos.esim.service.kms.KmsResponse;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
import org.web3j.crypto.RawTransaction;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.ReadonlyTransactionManager;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Numeric;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static com.topos.esim.service.chain.wrapper.ReusableStandardCollateralPaymentV1.FUNC_ISSUPPORTEDTOKEN;

@Slf4j
@Component
public class ReusableStandardCollateralPaymentContractImpl implements ReusableStandardCollateralPaymentContract {

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private KmsConfig kmsConfig;

    @Resource
    private Web3jClient web3jClient;

    @Resource
    private KmsService kmsService;

    @Resource
    private KmsAccountService kmsAccountService;


    @Resource
    private WalletTransactionService walletTransactionService;

    public static final String CREATED_EVENT_TOPIC = EventEncoder.encode(ReusableStandardCollateralPaymentV1.ORDERCREATED_EVENT);

    public static final String COMPLETED_EVENT_TOPIC = EventEncoder.encode(ReusableStandardCollateralPaymentV1.ORDERCOMPLETED_EVENT);

    public static final String CANCELED_EVENT_TOPIC = EventEncoder.encode(ReusableStandardCollateralPaymentV1.ORDERCANCELED_EVENT);


    @Override
    public Boolean isSupportedToken(int tokenId){
        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());
        long chainId = network.getChainId();

        Web3j web3j = web3jClient.getWeb3j(systemConfig.getNetworkId());

        ReusableStandardCollateralPaymentV1 contract = ReusableStandardCollateralPaymentV1.load(network.getTopupContract(), web3j, new ReadonlyTransactionManager(web3j, Web3jClient.FROM_ADDRESS), new DefaultGasProvider());

        try {
            return contract.isSupportedToken(BigInteger.valueOf(tokenId)).send();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @param userAddress
     * @param tokenId
     * @param amount
     * @param expire
     * @param metadata
     * @param receiveAuthorization
     * @return 返回合约交易hash
     *
     */

    @Override
    public String create(String userAddress, int tokenId, BigInteger amount, long expire, String metadata, byte[] receiveAuthorization) {

        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());
        long chainId = network.getChainId();


        //交易发送都使用system wallet
        KmsAccount kmsAccount = kmsAccountService.acquireKmsAccount();

        try{
            String systemKmsKeyId = kmsAccount.getKmsKeyId();
            String systemKmsAddress = kmsAccount.getAddress();

            BigInteger txNonce = walletTransactionService.getNonce(systemKmsAddress, systemConfig.getNetworkId());


            UnsignedTransaction unsignedTransaction = this.getCreateUnsignedTransaction(txNonce,
                    web3jClient.getTradeGasPrice(), web3jClient.getTradeGasLimit(), userAddress, tokenId, amount, expire, metadata, receiveAuthorization, chainId, network.getTopupContract());

            String txHashForSign = unsignedTransaction.getTxHashForSign();

            log.debug("请求KMS签名create交易, from: {}, to: {}", userAddress, network.getTopupContract());
            KmsResponse kmsResponse = kmsService.signRequest(systemKmsKeyId, txHashForSign);


            if (!KmsResponse.Status.SUCCESS.equals(kmsResponse.getStatus())) {
                log.error("调用充值合约的create方法，请求KMS签名失败, {}.", kmsResponse.getErrMsg());
                throw new BizException("failed to request KMS sign to create order");
            }
            //WalletTransaction walletTransaction = getWalletTransaction(issuerNonce, chainId, sysConfig.getMobileTopupPaymentContract(), unsignedTransaction, kmsResponse, kmsConfig.getkucoinPrivateKey().getAddress());

            String signedTransaction = TransactionHelper.getSignedTransaction(unsignedTransaction.getRawTransaction(), chainId, TransactionHelper.getSignatureData(kmsResponse.getSignature()));

            log.info("准备发送已签名的create交易, chainId:{}, 充值合约地址:{}",  chainId, network.getTopupContract());

            //发送交易(交易结果在监听事件中处理)
            EthSendTransaction ethSendTransaction = null;

            ethSendTransaction = web3jClient.getWeb3j(systemConfig.getNetworkId()).ethSendRawTransaction(signedTransaction).sendAsync().get();
            if (ethSendTransaction.hasError()) {
                log.error("调用充值合约的create方法出错, txHash:{}, errMessage:{}", ethSendTransaction.getTransactionHash(), ethSendTransaction.getError().getMessage());
                throw new BizException("failed to call topup contract create function");
            }

            return ethSendTransaction.getTransactionHash();

        } catch (Exception e) {
            log.error("failed to create order", e);
            throw new BizException("failed to create order");
        } finally {
            //只有交易发送后，才能释放
            kmsAccountService.releaseKmsAccount(kmsAccount);
        }

    }


    /**
     * 这个方法有system钱包发起
     * @param contractOrderId
     * @param recipient
     * @param amount
     */
    @Override
    public String complete(Long orderId, String contractOrderId, String recipient, BigInteger amount) {
        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());


        StopWatch stopWatch = new StopWatch("CallContractWatch orderID:" + orderId);




        //交易发送都使用system wallet
        KmsAccount kmsAccount = kmsAccountService.acquireKmsAccount();
        try {



            String systemKmsKeyId = kmsAccount.getKmsKeyId();
            String systemKmsAddress = kmsAccount.getAddress();

            BigInteger nonce = walletTransactionService.getNonce(systemKmsAddress, systemConfig.getNetworkId());
            long chainId = web3jClient.getNetworkMap().get(systemConfig.getNetworkId()).getChainId();

            UnsignedTransaction unsignedTransaction = this.getCompleteUnsignedTransaction(nonce,
                    web3jClient.getTradeGasPrice(), web3jClient.getTradeGasLimit(), contractOrderId, recipient, amount, chainId, network.getTopupContract());

            String unsignedTxHash = unsignedTransaction.getTxHashForSign();

            stopWatch.start("kms request");
            KmsResponse kmsResponse = kmsService.signRequest(systemKmsKeyId, unsignedTxHash);
            stopWatch.stop();

            if (!KmsResponse.Status.SUCCESS.equals(kmsResponse.getStatus())) {
                log.warn("调用充值合约的complete方法，请求KMS签名失败: {}.", kmsResponse.getErrMsg());
                throw new BizException("failed to request KMS sign to complete order");
            }
            String signedTransaction = TransactionHelper.getSignedTransaction(unsignedTransaction.getRawTransaction(), chainId, TransactionHelper.getSignatureData(kmsResponse.getSignature()));

            log.info("准备发送已签名的complete交易, chainId:{}, 充值合约地址:{}",  chainId, network.getTopupContract());

            //发送交易(交易结果在监听事件中处理)
            stopWatch.start("send transaction");
            EthSendTransaction ethSendTransaction = web3jClient.getWeb3j(systemConfig.getNetworkId()).ethSendRawTransaction(signedTransaction).sendAsync().get();
            stopWatch.stop();


            if (ethSendTransaction.hasError()) {
                log.error("调用充值合约的complete方法出错, txHash:{}, errMessage:{}", ethSendTransaction.getTransactionHash(), ethSendTransaction.getError().getMessage());
                throw new BizException("failed to call topup contract complete function");
            }

            return ethSendTransaction.getTransactionHash();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("failed to complete order", e);
            throw new BizException("failed to complete order");
        }finally {
            log.debug(stopWatch.prettyPrint());

            kmsAccountService.releaseKmsAccount(kmsAccount);
        }



    }

    /**
     * 这个方法有system钱包发起
     * @param contractOrderId
     */
    @Override
    public String cancel(String contractOrderId) {
        Network network = web3jClient.getNetworkMap().get(systemConfig.getNetworkId());


        //交易发送都使用system wallet
        KmsAccount kmsAccount = kmsAccountService.acquireKmsAccount();
        try {
            String systemKmsKeyId = kmsAccount.getKmsKeyId();
            String systemKmsAddress = kmsAccount.getAddress();


            BigInteger nonce = walletTransactionService.getNonce(systemKmsAddress, systemConfig.getNetworkId());
            long chainId = web3jClient.getNetworkMap().get(systemConfig.getNetworkId()).getChainId();

            UnsignedTransaction unsignedTransaction = this.getCancelUnsignedTransaction(nonce,
                    web3jClient.getTradeGasPrice(), web3jClient.getTradeGasLimit(), contractOrderId, chainId, network.getTopupContract());

            String unsignedTxHash = unsignedTransaction.getTxHashForSign();

            KmsResponse kmsResponse = kmsService.signRequest(systemKmsKeyId, unsignedTxHash);

            if (!KmsResponse.Status.SUCCESS.equals(kmsResponse.getStatus())) {
                log.error("调用充值合约的cancel方法，请求KMS签名失败: {}.", kmsResponse.getErrMsg());
                throw new BizException("failed to request KMS sign to complete order");
            }
            String signedTransaction = TransactionHelper.getSignedTransaction(unsignedTransaction.getRawTransaction(), chainId, TransactionHelper.getSignatureData(kmsResponse.getSignature()));

            log.info("准备发送已签名的cancel交易, chainId:{}, 充值合约地址:{}",  chainId, network.getTopupContract());

            //发送交易(交易结果在监听事件中处理)
            EthSendTransaction ethSendTransaction = web3jClient.getWeb3j(systemConfig.getNetworkId()).ethSendRawTransaction(signedTransaction).sendAsync().get();
            if (ethSendTransaction.hasError()) {
                log.error("调用充值合约的cancel方法出错, txHash:{}, errMessage:{}", ethSendTransaction.getTransactionHash(), ethSendTransaction.getError().getMessage());
                throw new BizException("failed to call topup contract cancel function");
            }

            return ethSendTransaction.getTransactionHash();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("failed to cancel order", e);
            throw new BizException("failed to cancel order");
        }finally {
            kmsAccountService.releaseKmsAccount(kmsAccount);
        }

    }




    @Override
    public ContractOrderCreated getContractOrderCreatedEvent(TransactionReceipt transactionReceipt) {

        List<ReusableStandardCollateralPaymentV1.OrderCreatedEventResponse> eventResponseList = ReusableStandardCollateralPaymentV1.getOrderCreatedEvents(transactionReceipt);

        ReusableStandardCollateralPaymentV1.OrderCreatedEventResponse first = eventResponseList.get(0);

        ContractOrderCreated contractOrderCreated = new ContractOrderCreated();
        contractOrderCreated.setContractOrderId(Numeric.toHexString(first.orderId));
        contractOrderCreated.setUniqueID(first.uniqueID);
        contractOrderCreated.setTokenContract(first.token);
        contractOrderCreated.setFrom(first.from);
        contractOrderCreated.setAmount(first.amount);
        contractOrderCreated.setMetadata(first.metadata);
        contractOrderCreated.setTimestamp(first.timestamp.longValue());
        return contractOrderCreated;

    }

    @Override
    public ContractOrderCompleted getContractOrderCompletedEvent(TransactionReceipt transactionReceipt) {

        List<ReusableStandardCollateralPaymentV1.OrderCompletedEventResponse> eventResponseList = ReusableStandardCollateralPaymentV1.getOrderCompletedEvents(transactionReceipt);

        ReusableStandardCollateralPaymentV1.OrderCompletedEventResponse first = eventResponseList.get(0);

        ContractOrderCompleted contractOrderCompleted = new ContractOrderCompleted();

        contractOrderCompleted.setContractOrderId(Numeric.toHexString(first.orderId));
        contractOrderCompleted.setReceipt(first.recipient);
        contractOrderCompleted.setCaller(first.caller);
        contractOrderCompleted.setTimestamp(first.timestamp.longValue());

        return contractOrderCompleted;
    }

    @Override
    public ContractOrderCanceled getContractOrderCanceledEvent(TransactionReceipt transactionReceipt) {

        List<ReusableStandardCollateralPaymentV1.OrderCanceledEventResponse> eventResponseList = ReusableStandardCollateralPaymentV1.getOrderCanceledEvents(transactionReceipt);

        ReusableStandardCollateralPaymentV1.OrderCanceledEventResponse first = eventResponseList.get(0);
        ContractOrderCanceled contractOrderCanceled = new ContractOrderCanceled();

        contractOrderCanceled.setContractOrderId(Numeric.toHexString(first.orderId));
        contractOrderCanceled.setCaller(first.caller);
        contractOrderCanceled.setTimestamp(first.timestamp.longValue());
        return contractOrderCanceled;
    }


    private UnsignedTransaction getCreateUnsignedTransaction(BigInteger nonce, BigInteger gasPrice, BigInteger gasLimit, String userAddress, int tokenId, BigInteger amount, Long expire, String metadata, byte[] receiveAuthorization, Long chainId, String paymentContract) {
        Function function = new Function(
                ReusableStandardCollateralPaymentV1.FUNC_CREATE,
                Arrays.<Type>asList(
                        new Utf8String(userAddress),
                        new Uint8(tokenId),
                        new Uint256(amount),
                        new Uint256(expire),
                        new Utf8String(metadata),
                        new DynamicBytes(receiveAuthorization)),
                Collections.<TypeReference<?>>emptyList());
        String data = FunctionEncoder.encode(function);

        RawTransaction rawTransaction =
                TransactionHelper.createRawTransaction(nonce, gasPrice, gasLimit, paymentContract, BigInteger.ZERO, data);
        String txHashForSign = TransactionHelper.getTransactionHashForSign(rawTransaction, chainId);
        return UnsignedTransaction.create(rawTransaction, txHashForSign);
    }


    private UnsignedTransaction getCompleteUnsignedTransaction(BigInteger nonce, BigInteger gasPrice, BigInteger gasLimit, String contractOrderId, String recipient, BigInteger amount, Long chainId, String paymentContract) {
        Function function = new Function(
                ReusableStandardCollateralPaymentV1.FUNC_COMPLETE,
                Arrays.<Type>asList(
                        new Bytes32(Numeric.hexStringToByteArray(contractOrderId)),
                        new Address(recipient),
                        new Uint256(amount)),
                Collections.<TypeReference<?>>emptyList());
        String data = FunctionEncoder.encode(function);

        RawTransaction rawTransaction =
                TransactionHelper.createRawTransaction(nonce, gasPrice, gasLimit, paymentContract, BigInteger.ZERO, data);
        String txHashForSign = TransactionHelper.getTransactionHashForSign(rawTransaction, chainId);
        return UnsignedTransaction.create(rawTransaction, txHashForSign);
    }

    private UnsignedTransaction getCancelUnsignedTransaction(BigInteger nonce, BigInteger gasPrice, BigInteger gasLimit, String contractOrderId, Long chainId, String paymentContract) {
        Function function = new Function(
                ReusableStandardCollateralPaymentV1.FUNC_CANCEL,
                Arrays.<Type>asList(
                        new Bytes32(Numeric.hexStringToByteArray(contractOrderId))),
                Collections.<TypeReference<?>>emptyList());
        String data = FunctionEncoder.encode(function);

        RawTransaction rawTransaction =
                TransactionHelper.createRawTransaction(nonce, gasPrice, gasLimit, paymentContract, BigInteger.ZERO, data);
        String txHashForSign = TransactionHelper.getTransactionHashForSign(rawTransaction, chainId);
        return UnsignedTransaction.create(rawTransaction, txHashForSign);
    }

}
