package com.topos.esim.dao.mapper;


import com.topos.esim.dao.entity.Network;

import java.util.List;

/**
 * @author Administrator
 * @description 针对表【network】的数据库操作Mapper
 * @createDate 2024-07-24 11:56:41
 * @Entity com.platon.earn.dao.entity.Network
 */
public interface NetworkMapper {

    /**
     * 查询所有兼容以太系的链信息
     *
     * @return
     */
    List<Network> findAllCompatibilityEth();

    /**
     * 更新同步区块信息
     *
     * @param id
     * @param dbBlock
     * @param chainBlock
     */
    void updateSyncBlockNumber(Integer id, long dbBlock, long chainBlock);

    Network findById(Integer networkId);
}




