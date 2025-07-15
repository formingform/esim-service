package com.topos.esim.service.chain.util;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.Network;
import com.topos.esim.service.chain.enums.CodeEnum;
import com.topos.esim.service.chain.enums.Web3jProtocolEnum;
import com.topos.esim.service.chain.exception.AppException;
import com.topos.esim.service.chain.function.ExceptionSupplier;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import org.springframework.stereotype.Component;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.Request;
import org.web3j.protocol.core.Response;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthBlock;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.websocket.WebSocketService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;
import org.web3j.utils.RevertReasonExtractor;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class Web3jClient {

    @Resource
    private SystemConfig systemConfig;
    @Getter
    private Map<Integer, Network> networkMap = new ConcurrentHashMap<>();

    private Map<Integer, List<Web3j>> netWorkWeb3jMap = new ConcurrentHashMap<>();

    public static final String FROM_ADDRESS = "0x3E1943290eEceF30143118A8D30Bd69d66d76463";

    public static final ContractGasProvider GAS_PROVIDER = new DefaultGasProvider() {
        @Override
        public BigInteger getGasPrice(String contractFunc) {
            return GAS_PRICE;
        }

        @Override
        public BigInteger getGasLimit(String contractFunc) {
            return GAS_LIMIT;
        }
    };

    public void init(List<Network> networkList) {
        log.info("load network info");
        networkMap = networkList.stream().collect(Collectors.toMap(Network::getId, n -> n));
        for (Network network : networkList) {
            getWeb3j(network.getHttpRpc()).ifPresent(item ->
            {
                if (netWorkWeb3jMap.get(network.getId()) == null) {
                    List<Web3j> web3jList = new ArrayList<>();
                    web3jList.add(item);
                    netWorkWeb3jMap.put(network.getId(), web3jList);
                } else {
                    netWorkWeb3jMap.get(network.getId()).add(item);
                }
            });
        }
    }

    private Optional<Web3j> getWeb3j(String url) {
        if (url.toLowerCase().startsWith(Web3jProtocolEnum.HTTP.getHead()) || url.toLowerCase().startsWith(Web3jProtocolEnum.HTTPS.getHead())) {
            return Optional.of(Web3j.build(new HttpService(url, new CustomOkHttpClient(30, 0),false)));
        }
        if (url.toLowerCase().startsWith(Web3jProtocolEnum.WS.getHead()) || url.toLowerCase().startsWith(Web3jProtocolEnum.WSS.getHead())) {
            WebSocketService webSocketService = new WebSocketService(url, false);
            try {
                webSocketService.connect();
            } catch (ConnectException e) {
                log.error("ws connect exception ! ", e);
            }
            return Optional.of(Web3j.build(webSocketService));
        }
        return Optional.empty();
    }

    public synchronized Web3j getWeb3j(Integer netWorkId) {
        return netWorkWeb3jMap.get(netWorkId).get(0);
    }

    public Network getNetWorkById(Integer netWorkId) {
        return networkMap.get(netWorkId);
    }

    public EthBlock.Block getBlockWithFullTransaction(Integer netWorkId, Long blockNumber) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetBlockByNumber(DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber)), true)).getBlock();
    }

    public EthBlock.Block getBlock(Integer netWorkId, Long blockNumber) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetBlockByNumber(DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber)), false)).getBlock();
    }

    public EthBlock.Block getBlockWithFullTransaction(Integer netWorkId, String blockHash) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetBlockByHash(blockHash, true)).getBlock();
    }

    public Optional<TransactionReceipt> getTransactionReceipt(Integer netWorkId, String hash) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetTransactionReceipt(hash))
                .getTransactionReceipt();
    }


    /**
     * 获取交易的回执, 重试6次，每次重试间隔2秒
     *
     * @param netWorkId
     * @param hash
     * @return
     */
    public Optional<TransactionReceipt> waitTransactionReceipt(Integer netWorkId, String hash) {
        TransactionReceiptProcessor receiptProcessor = new PollingTransactionReceiptProcessor(
                getWeb3j(netWorkId),
                2000,
                30);
        try {
            return Optional.ofNullable(receiptProcessor.waitForTransactionReceipt(hash));
        } catch (Exception e) {
            log.error("wait transaction receipt:" + hash, e);
            return Optional.empty();
        }
    }

    public Optional<byte[]> getDomainSeparator(Integer netWorkId, String eip7212Contract) {
        String methodName = "DOMAIN_SEPARATOR";
        byte[] _domainSeparator = null;

        List<Type> inputParameters = new ArrayList<>();
        List<TypeReference<?>> outputParameters = new ArrayList<>();

        TypeReference<Bytes32> typeReference = new TypeReference<Bytes32>() {
        };
        outputParameters.add(typeReference);

        Function function = new Function(methodName, inputParameters, outputParameters);

        String data = FunctionEncoder.encode(function);
        Transaction transaction = Transaction.createEthCallTransaction(systemConfig.getTempEoaAddress(), eip7212Contract, data);

        EthCall ethCall;
        try {
            ethCall = getWeb3j(netWorkId).ethCall(transaction, DefaultBlockParameterName.LATEST).sendAsync().get();

            log.debug("getDomainSeparator ethCall, response:{}", JSON.toJSONString(ethCall));

            if(ethCall.hasError()){
                log.debug("getDomainSeparator ethCal, error:{}", ethCall.getError().getMessage());
                return Optional.empty();
            }

            List<Type> results = FunctionReturnDecoder.decode(ethCall.getValue(), function.getOutputParameters());
            Bytes32 _domainSeparatorBytes32 = (Bytes32) results.get(0);

            _domainSeparator = _domainSeparatorBytes32.getValue();
        } catch (Exception e) {
            log.error("调用合约的DOMAIN_SEPARATOR()(bytes32)方法出错", e);
        }
        return Optional.ofNullable(_domainSeparator);
    }

    /**
     * 获取ERC-20 token指定地址余额
     *
     * @param erc20ContractAddress 合约地址
     * @param address         查询地址
     * @return
     * @throws ExecutionException
     * @throws InterruptedException
     */
    public BigInteger getERC20Balance(Integer netWorkId, String erc20ContractAddress, String address) throws ExecutionException, InterruptedException {
        Function function = new Function("balanceOf",
                Arrays.asList(new Address(address)),
                Arrays.asList(new TypeReference<Uint256>() {}));

        log.debug("getERC20Balance ethCall, request:{}", JSON.toJSONString(function));

        String encode = FunctionEncoder.encode(function);
        Transaction ethCallTransaction = Transaction.createEthCallTransaction(systemConfig.getTempEoaAddress(), erc20ContractAddress, encode);
        EthCall ethCall = getWeb3j(netWorkId).ethCall(ethCallTransaction, DefaultBlockParameterName.LATEST).sendAsync().get();

        log.debug("getERC20Balance ethCall, response:{}", JSON.toJSONString(ethCall));

        if(ethCall.hasError()){
            log.debug("getERC20Balance ethCal, error:{}", ethCall.getError().getMessage());
            throw new BizException("cannot get ERC20Balance");
        }

        List<Type> results = FunctionReturnDecoder.decode( ethCall.getValue(), function.getOutputParameters());

        BigInteger value = BigInteger.ZERO;
        if (results != null && results.size() > 0) {
            value = new BigInteger(String.valueOf(results.get(0).getValue()));
        }
        return value;
    }

    public String getERC20Balance(Web3j web3j, String address, String contractAddress) throws ExecutionException, InterruptedException {
        String methodName = "balanceOf";
        List<Type> inputParameters = new ArrayList<>();
        List<TypeReference<?>> outputParameters = new ArrayList<>();
        Address fromAddress = new Address(address);
        inputParameters.add(fromAddress);

        TypeReference<Uint256> typeReference = new TypeReference<Uint256>() {
        };
        outputParameters.add(typeReference);
        Function function = new Function(methodName, inputParameters, outputParameters);
        String data = FunctionEncoder.encode(function);
        Transaction transaction = Transaction.createEthCallTransaction(systemConfig.getTempEoaAddress(), contractAddress, data);

        EthCall ethCall;
        BigDecimal balanceValue = BigDecimal.ZERO;
        try {
            ethCall = web3j.ethCall(transaction, DefaultBlockParameterName.LATEST).send();
            List<Type> results = FunctionReturnDecoder.decode(ethCall.getValue(), function.getOutputParameters());
            Integer value = 0;
            if (results != null && results.size() > 0) {
                value = Integer.parseInt(String.valueOf(results.get(0).getValue()));
            }
            balanceValue = new BigDecimal(value).movePointLeft(6);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return balanceValue.toString();

    }

    /**
     * 直接使用ethCall，获取合约交易revert reason
     * 一般来说，这种合约调用不会带value的，所以缺省就是BigInteger.ZERO
     * @param netWorkId
     * @param blockNumber
     * @param from
     * @param to
     * @param input
     * @return
     */
    public String getRevertReason(Integer netWorkId, Long blockNumber, String from, String to, String input) {
        try {
            return getWeb3j(netWorkId).ethCall(
                            Transaction.createEthCallTransaction(from, to, input),
                            DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber))
                    ).send().getRevertReason();
        } catch (IOException e) {

            log.error("查询行业交易revert reason出错", e);
            return "";
        }
    }


    /**
     * 利用web3j封装的RevertReasonExtractor，获取合约交易revert reason
     * （其实RevertReasonExtractor内部也是使用ethCall调用)
     * 一般来说，这种合约调用不会带value的，所以缺省就是BigInteger.ZERO
     * @param netWorkId
     * @param transactionReceipt
     * @param input
     * @return
     */
    public String getRevertReason(Integer netWorkId, TransactionReceipt transactionReceipt, String input) {
        try {
            return RevertReasonExtractor.retrieveRevertReason(transactionReceipt, input, getWeb3j(netWorkId), BigInteger.ZERO);
        } catch (IOException e) {
            log.error("查询行业交易revert reason出错", e);
            return "";
        }
    }

    public String getRevertReason(Integer netWorkId,  String txHash) {
        Optional<org.web3j.protocol.core.methods.response.Transaction> transactionOptional = this.getTransaction(netWorkId, txHash);
        if (transactionOptional.isPresent()) {
            org.web3j.protocol.core.methods.response.Transaction transaction = transactionOptional.get();
            return this.getRevertReason(netWorkId, transaction.getBlockNumber().longValue(), transaction.getFrom(), transaction.getTo(), transaction.getInput());
        }
        return "";
    }


    public Optional<org.web3j.protocol.core.methods.response.Transaction> getTransaction(Integer netWorkId, String hash) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetTransactionByHash(hash)).getTransaction();
    }

    public BigInteger getNonce(Integer netWorkId, String address) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetTransactionCount(address, DefaultBlockParameterName.LATEST)).getTransactionCount();
    }

    public BigInteger getBalance(Integer netWorkId, String address) {
        return queryRpc(() -> getWeb3j(netWorkId).ethGetBalance(address, DefaultBlockParameterName.LATEST)).getBalance();
    }

    public String sendRawTransaction(Integer netWorkId, String signMessage) {
        return queryRpc(() -> getWeb3j(netWorkId).ethSendRawTransaction(signMessage)).getTransactionHash();

    }


    private <R extends Response<?>> R queryRpc(ExceptionSupplier<Request<?, R>> supplier) {
        R response;
        try {
            response = supplier.get().send();
        } catch (SocketTimeoutException e) {
            throw new AppException(CodeEnum.CALL_RPC_READ_TIMEOUT, CodeEnum.CALL_RPC_READ_TIMEOUT.getName(), e);
        } catch (IOException e) {
            throw new AppException(CodeEnum.CALL_RPC_NET_ERROR, CodeEnum.CALL_RPC_NET_ERROR.getName(), e);
        } catch (Exception e) {
            throw new AppException(CodeEnum.CALL_RPC_ERROR, CodeEnum.CALL_RPC_ERROR.getName(), e);
        }

        if (response == null) {
            throw new AppException(CodeEnum.CALL_RPC_BIZ_ERROR, CodeEnum.CALL_RPC_BIZ_ERROR.getName());
        }

        if (response.hasError()) {
            int rpcCode = response.getError().getCode();
            String rpcMessage = response.getError().getMessage();
            if (rpcCode == -32000) {
                if ("nonce too low".equals(rpcMessage)) {
                    throw new AppException(CodeEnum.TX_NONCE_TOO_LOW, rpcMessage);
                } else if ("insufficient funds for gas * price + value".equals(rpcMessage)) {
                    throw new AppException(CodeEnum.TX_INSUFFICIENT_FUND, rpcMessage);
                } else if ("exceeds block gas limit".equals(rpcMessage)) {
                    throw new AppException(CodeEnum.TX_EXCEEDS_BLOCK_GAS_LIMIT, rpcMessage);
                } else {
                    throw new AppException(CodeEnum.TX_KNOWN_TX, rpcMessage);
                }
            }
            throw new AppException(CodeEnum.CALL_RPC_BIZ_ERROR, rpcMessage);
        }
        return response;
    }


    public BigInteger getGasPrice() throws IOException {
        return getWeb3j(systemConfig.getNetworkId()).ethGasPrice().send().getGasPrice();
    }


    public BigInteger getTradeGasPrice(){
        if (null != systemConfig.getGasPrice()) {
            return systemConfig.getGasPrice();
        } else {

            try {
                BigInteger gasPrice = this.getGasPrice();
                // 在链上的平均Gas Price上增加一定的比例,可以加快交易被打包出块的概率
                BigInteger increase = new BigDecimal(gasPrice).multiply(systemConfig.getGasPriceMakeupPercent()).toBigInteger();
                return gasPrice.add(increase);
            } catch (IOException e) {
                log.error("ethGasPrice().send() error", e);
                return systemConfig.getGasPrice();
            }
        }
    }


    public BigInteger getTradeGasLimit() {
        return systemConfig.getGasLimit();
    }

    /*public static void main(String[] args){
        Web3j web3j = Web3j.build(new HttpService("https://devnet2openapi.platon.network/rpc", false));


        String methodName = "DOMAIN_SEPARATOR";
        String _domainSeparator = null;

        List<Type> inputParameters = new ArrayList<>();
        List<TypeReference<?>> outputParameters = new ArrayList<>();

        TypeReference<Bytes32> typeReference = new TypeReference<Bytes32>() {
        };
        outputParameters.add(typeReference);

        Function function = new Function(methodName, inputParameters, outputParameters);

        String data = FunctionEncoder.encode(function);
        org.web3j.protocol.core.methods.request.Transaction transaction = org.web3j.protocol.core.methods.request.Transaction.createEthCallTransaction("0xb2013ef3fc16b241b96ee5dffb4fb825da7cd987", "0x877149B4428A731fF08A301103EBFB7BE7ad4183", data);

        EthCall ethCall;
        try {
            ethCall = web3j.ethCall(transaction, DefaultBlockParameterName.LATEST).sendAsync().get();
            List<Type> results = FunctionReturnDecoder.decode(ethCall.getValue(), function.getOutputParameters());
            Bytes32  _domainSeparatorBytes32= (Bytes32) results.get(0);
            _domainSeparator = Numeric.toHexString(_domainSeparatorBytes32.getValue());

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        System.out.println("_domainSeparator:::" + _domainSeparator);
        web3j.shutdown();
    }*/



}
