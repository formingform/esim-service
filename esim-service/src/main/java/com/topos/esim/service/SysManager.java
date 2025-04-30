package com.topos.esim.service;


import com.topos.esim.dao.entity.Network;
import com.topos.esim.service.chain.util.Web3jClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author Administrator
 */
@Service
public class SysManager {

    @Resource
    private NetworkService networkService;

    @Resource
    private Web3jClient web3jClient;

    public void initChainModel() {
        web3jClient.init(networkService.findAllCompatibilityEth());
    }

    public Network getNetwork(Integer networkId) {
        return networkService.findById(networkId);
    }


}
