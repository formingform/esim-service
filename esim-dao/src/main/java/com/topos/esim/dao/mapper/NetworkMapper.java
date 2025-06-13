package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Network;

import java.util.List;

/**
* @author joey
* @description 针对表【network(网络信息表)】的数据库操作Mapper
* @createDate 2025-06-11 16:24:09
* @Entity com.topos.esim.dao.entity.Network
*/
public interface NetworkMapper {

    int deleteByPrimaryKey(Integer id);

    int insert(Network record);

    int insertSelective(Network record);

    Network selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Network record);

    int updateByPrimaryKey(Network record);

    /**
     * 查询所有兼容以太系的链信息
     *
     * @return
     */
    List<Network> listAll();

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
