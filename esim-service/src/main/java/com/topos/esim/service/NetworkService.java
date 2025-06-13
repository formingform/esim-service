package com.topos.esim.service;


import com.topos.esim.dao.entity.Network;
import com.topos.esim.dao.mapper.NetworkMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Administrator
 */
@Service
public class NetworkService {

    @Resource
    private NetworkMapper networkMapper;

    public List<Network> listAll() {
        return networkMapper.listAll();
    }

    public void updateSyncBlockNumber(Integer id, long dbBlock, long chainBlock) {
        networkMapper.updateSyncBlockNumber(id,dbBlock,chainBlock);
    }

    public Network findById(Integer networkId) {
        return networkMapper.findById(networkId);
    }
}
