package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.FaultyOrders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【faulty_orders(异常订单表)】的数据库操作Mapper
* @createDate 2025-06-26 15:36:24
* @Entity com.topos.esim.dao.entity.FaultyOrders
*/
public interface FaultyOrdersMapper {

    int deleteByPrimaryKey(Long id);

    int insert(FaultyOrders record);

    int insertSelective(FaultyOrders record);

    FaultyOrders selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(FaultyOrders record);

    int updateByPrimaryKey(FaultyOrders record);

    void insertBatchFaultyOrders(@Param("faultyOrdersList") List<FaultyOrders> faultyOrdersList);
}
