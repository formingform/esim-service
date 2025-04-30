package com.topos.esim.service.chain.wrapper;

import io.reactivex.Flowable;
import org.web3j.abi.EventEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.request.EthFilter;
import org.web3j.protocol.core.methods.response.BaseEventResponse;
import org.web3j.protocol.core.methods.response.Log;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * <p>Auto generated code.
 * <p><strong>Do not modify!</strong>
 * <p>Please use the <a href="https://docs.web3j.io/command_line.html">web3j command line tools</a>,
 * or the org.web3j.codegen.SolidityFunctionWrapperGenerator in the 
 * <a href="https://github.com/web3j/web3j/tree/main/codegen">codegen module</a> to update.
 *
 * <p>Generated with web3j version 1.6.0.
 */
@SuppressWarnings("rawtypes")
public class EIP3009 extends Contract {
    public static final String BINARY = "[\n"
            + "\t{\n"
            + "\t\t\"anonymous\": false,\n"
            + "\t\t\"inputs\": [\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"indexed\": true,\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"authorizer\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"indexed\": true,\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"nonce\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t}\n"
            + "\t\t],\n"
            + "\t\t\"name\": \"AuthorizationUsed\",\n"
            + "\t\t\"type\": \"event\"\n"
            + "\t},\n"
            + "\t{\n"
            + "\t\t\"inputs\": [\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"authorizer\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"nonce\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t}\n"
            + "\t\t],\n"
            + "\t\t\"name\": \"authorizationState\",\n"
            + "\t\t\"outputs\": [\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bool\",\n"
            + "\t\t\t\t\"name\": \"\",\n"
            + "\t\t\t\t\"type\": \"bool\"\n"
            + "\t\t\t}\n"
            + "\t\t],\n"
            + "\t\t\"stateMutability\": \"view\",\n"
            + "\t\t\"type\": \"function\"\n"
            + "\t},\n"
            + "\t{\n"
            + "\t\t\"inputs\": [\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"from\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"to\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"value\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"validAfter\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"validBefore\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"nonce\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint8\",\n"
            + "\t\t\t\t\"name\": \"v\",\n"
            + "\t\t\t\t\"type\": \"uint8\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"r\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"s\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t}\n"
            + "\t\t],\n"
            + "\t\t\"name\": \"receiveWithAuthorization\",\n"
            + "\t\t\"outputs\": [],\n"
            + "\t\t\"stateMutability\": \"nonpayable\",\n"
            + "\t\t\"type\": \"function\"\n"
            + "\t},\n"
            + "\t{\n"
            + "\t\t\"inputs\": [\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"from\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"address\",\n"
            + "\t\t\t\t\"name\": \"to\",\n"
            + "\t\t\t\t\"type\": \"address\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"value\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"validAfter\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint256\",\n"
            + "\t\t\t\t\"name\": \"validBefore\",\n"
            + "\t\t\t\t\"type\": \"uint256\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"nonce\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"uint8\",\n"
            + "\t\t\t\t\"name\": \"v\",\n"
            + "\t\t\t\t\"type\": \"uint8\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"r\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t},\n"
            + "\t\t\t{\n"
            + "\t\t\t\t\"internalType\": \"bytes32\",\n"
            + "\t\t\t\t\"name\": \"s\",\n"
            + "\t\t\t\t\"type\": \"bytes32\"\n"
            + "\t\t\t}\n"
            + "\t\t],\n"
            + "\t\t\"name\": \"transferWithAuthorization\",\n"
            + "\t\t\"outputs\": [],\n"
            + "\t\t\"stateMutability\": \"nonpayable\",\n"
            + "\t\t\"type\": \"function\"\n"
            + "\t}\n"
            + "]";

    private static String librariesLinkedBinary;

    public static final String FUNC_AUTHORIZATIONSTATE = "authorizationState";

    public static final String FUNC_RECEIVEWITHAUTHORIZATION = "receiveWithAuthorization";

    public static final String FUNC_TRANSFERWITHAUTHORIZATION = "transferWithAuthorization";

    public static final Event AUTHORIZATIONUSED_EVENT = new Event("AuthorizationUsed", 
            Arrays.<TypeReference<?>>asList(new TypeReference<Address>(true) {}, new TypeReference<Bytes32>(true) {}));
    ;

    @Deprecated
    protected EIP3009(String contractAddress, Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    protected EIP3009(String contractAddress, Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    @Deprecated
    protected EIP3009(String contractAddress, Web3j web3j, TransactionManager transactionManager,
            BigInteger gasPrice, BigInteger gasLimit) {
        super(BINARY, contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    protected EIP3009(String contractAddress, Web3j web3j, TransactionManager transactionManager,
            ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static List<AuthorizationUsedEventResponse> getAuthorizationUsedEvents(
            TransactionReceipt transactionReceipt) {
        List<EventValuesWithLog> valueList = staticExtractEventParametersWithLog(AUTHORIZATIONUSED_EVENT, transactionReceipt);
        ArrayList<AuthorizationUsedEventResponse> responses = new ArrayList<AuthorizationUsedEventResponse>(valueList.size());
        for (EventValuesWithLog eventValues : valueList) {
            AuthorizationUsedEventResponse typedResponse = new AuthorizationUsedEventResponse();
            typedResponse.log = eventValues.getLog();
            typedResponse.authorizer = (String) eventValues.getIndexedValues().get(0).getValue();
            typedResponse.nonce = (byte[]) eventValues.getIndexedValues().get(1).getValue();
            responses.add(typedResponse);
        }
        return responses;
    }

    public static AuthorizationUsedEventResponse getAuthorizationUsedEventFromLog(Log log) {
        EventValuesWithLog eventValues = staticExtractEventParametersWithLog(AUTHORIZATIONUSED_EVENT, log);
        AuthorizationUsedEventResponse typedResponse = new AuthorizationUsedEventResponse();
        typedResponse.log = log;
        typedResponse.authorizer = (String) eventValues.getIndexedValues().get(0).getValue();
        typedResponse.nonce = (byte[]) eventValues.getIndexedValues().get(1).getValue();
        return typedResponse;
    }

    public Flowable<AuthorizationUsedEventResponse> authorizationUsedEventFlowable(
            EthFilter filter) {
        return web3j.ethLogFlowable(filter).map(log -> getAuthorizationUsedEventFromLog(log));
    }

    public Flowable<AuthorizationUsedEventResponse> authorizationUsedEventFlowable(
            DefaultBlockParameter startBlock, DefaultBlockParameter endBlock) {
        EthFilter filter = new EthFilter(startBlock, endBlock, getContractAddress());
        filter.addSingleTopic(EventEncoder.encode(AUTHORIZATIONUSED_EVENT));
        return authorizationUsedEventFlowable(filter);
    }

    public RemoteFunctionCall<Boolean> authorizationState(String authorizer, byte[] nonce) {
        final Function function = new Function(FUNC_AUTHORIZATIONSTATE, 
                Arrays.<Type>asList(new Address(160, authorizer),
                new Bytes32(nonce)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Bool>() {}));
        return executeRemoteCallSingleValueReturn(function, Boolean.class);
    }

    public RemoteFunctionCall<TransactionReceipt> receiveWithAuthorization(String from, String to,
            BigInteger value, BigInteger validAfter, BigInteger validBefore, byte[] nonce,
            BigInteger v, byte[] r, byte[] s) {
        final Function function = new Function(
                FUNC_RECEIVEWITHAUTHORIZATION, 
                Arrays.<Type>asList(new Address(160, from),
                new Address(160, to),
                new org.web3j.abi.datatypes.generated.Uint256(value), 
                new org.web3j.abi.datatypes.generated.Uint256(validAfter), 
                new org.web3j.abi.datatypes.generated.Uint256(validBefore), 
                new Bytes32(nonce),
                new org.web3j.abi.datatypes.generated.Uint8(v), 
                new Bytes32(r),
                new Bytes32(s)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> transferWithAuthorization(String from, String to,
            BigInteger value, BigInteger validAfter, BigInteger validBefore, byte[] nonce,
            BigInteger v, byte[] r, byte[] s) {
        final Function function = new Function(
                FUNC_TRANSFERWITHAUTHORIZATION, 
                Arrays.<Type>asList(new Address(160, from),
                new Address(160, to),
                new org.web3j.abi.datatypes.generated.Uint256(value), 
                new org.web3j.abi.datatypes.generated.Uint256(validAfter), 
                new org.web3j.abi.datatypes.generated.Uint256(validBefore), 
                new Bytes32(nonce),
                new org.web3j.abi.datatypes.generated.Uint8(v), 
                new Bytes32(r),
                new Bytes32(s)),
                Collections.<TypeReference<?>>emptyList());
        return executeRemoteCallTransaction(function);
    }

    @Deprecated
    public static EIP3009 load(String contractAddress, Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        return new EIP3009(contractAddress, web3j, credentials, gasPrice, gasLimit);
    }

    @Deprecated
    public static EIP3009 load(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, BigInteger gasPrice, BigInteger gasLimit) {
        return new EIP3009(contractAddress, web3j, transactionManager, gasPrice, gasLimit);
    }

    public static EIP3009 load(String contractAddress, Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        return new EIP3009(contractAddress, web3j, credentials, contractGasProvider);
    }

    public static EIP3009 load(String contractAddress, Web3j web3j,
            TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        return new EIP3009(contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public static RemoteCall<EIP3009> deploy(Web3j web3j, Credentials credentials,
            ContractGasProvider contractGasProvider) {
        return deployRemoteCall(EIP3009.class, web3j, credentials, contractGasProvider, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<EIP3009> deploy(Web3j web3j, Credentials credentials,
            BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(EIP3009.class, web3j, credentials, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    public static RemoteCall<EIP3009> deploy(Web3j web3j, TransactionManager transactionManager,
            ContractGasProvider contractGasProvider) {
        return deployRemoteCall(EIP3009.class, web3j, transactionManager, contractGasProvider, getDeploymentBinary(), "");
    }

    @Deprecated
    public static RemoteCall<EIP3009> deploy(Web3j web3j, TransactionManager transactionManager,
            BigInteger gasPrice, BigInteger gasLimit) {
        return deployRemoteCall(EIP3009.class, web3j, transactionManager, gasPrice, gasLimit, getDeploymentBinary(), "");
    }

    public static void linkLibraries(List<LinkReference> references) {
        librariesLinkedBinary = linkBinaryWithReferences(BINARY, references);
    }

    private static String getDeploymentBinary() {
        if (librariesLinkedBinary != null) {
            return librariesLinkedBinary;
        } else {
            return BINARY;
        }
    }

    public static class AuthorizationUsedEventResponse extends BaseEventResponse {
        public String authorizer;

        public byte[] nonce;
    }
}
