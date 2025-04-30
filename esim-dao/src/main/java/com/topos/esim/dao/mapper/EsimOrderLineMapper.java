package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.EsimOrderLine;

import java.util.List;

/**
* @author joey
* @description 针对表【esim_order_line(充值订单明细)】的数据库操作Mapper
* @createDate 2025-04-24 16:42:20
* @Entity com.topos.esim.dao.entity.EsimOrderLine
*/
public interface EsimOrderLineMapper {

    int deleteByPrimaryKey(Long id);

    int insert(EsimOrderLine record);

    int insertSelective(EsimOrderLine record);

    EsimOrderLine selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(EsimOrderLine record);

    int updateByPrimaryKey(EsimOrderLine record);

    void insertBatch(List<EsimOrderLine> esimOrderLines);
}
