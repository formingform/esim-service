package com.topos.esim.service.chain.impl;

import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.config.KmsConfig;
import com.topos.esim.service.chain.EIP3009Contract;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.chain.wrapper.EIP3009;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.web3j.protocol.Web3j;
import org.web3j.tx.ReadonlyTransactionManager;
import org.web3j.tx.gas.DefaultGasProvider;

import javax.annotation.Resource;

@Component
@Slf4j
public class EIP3009ContractImpl implements EIP3009Contract {

    @Resource
    private Web3jClient web3jClient;

    @Resource
    private SystemConfig systemConfig;


    @Resource
    private KmsConfig kmsConfig;

    @Resource
    private KmsService kmsService;


    @Override
    public EIP3009 load(int netWorkId, String contractAddress) {
        Web3j web3j = web3jClient.getWeb3j(netWorkId);
        EIP3009 contract = EIP3009.load(contractAddress, web3j, new ReadonlyTransactionManager(web3j, Web3jClient.FROM_ADDRESS), new DefaultGasProvider());

        return contract;
    }
}
