package com.topos.esim.service;

import com.topos.esim.service.chain.util.Web3jClient;
import lombok.Synchronized;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetTransactionCount;

import javax.annotation.Resource;
import java.math.BigInteger;

/**
 * 钱包发送交易流水表
 */
@Slf4j
@Service
public class WalletTransactionService {


    @Resource
    private Web3jClient web3jClient;

    public BigInteger getNonce(String userAddress, Integer networkId) {
        //查链上的nonce

        try {
            EthGetTransactionCount ethGetTransactionCount = web3jClient.getWeb3j(networkId).ethGetTransactionCount(userAddress, DefaultBlockParameterName.PENDING).send();
            if (ethGetTransactionCount.getTransactionCount().intValue() == 0) {
                ethGetTransactionCount = web3jClient.getWeb3j(networkId).ethGetTransactionCount(userAddress, DefaultBlockParameterName.LATEST).send();
            }
            return ethGetTransactionCount.getTransactionCount();
        } catch (Exception e) {
            log.error("get nonce by userAddress:{} error,error message:{}", userAddress, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

}
