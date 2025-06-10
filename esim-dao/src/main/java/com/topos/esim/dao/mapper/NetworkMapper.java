package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Network;

/**
* @author joey
* @description 针对表【network(网络信息表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.Network
*/
public interface NetworkMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Network record);

    int insertSelective(Network record);

    Network selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Network record);

    int updateByPrimaryKey(Network record);

}
