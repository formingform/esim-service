package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OrderPlan;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【order_plan(订单的ESIM卡套餐信息)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.OrderPlan
*/
public interface OrderPlanMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OrderPlan record);

    int insertSelective(OrderPlan record);

    OrderPlan selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OrderPlan record);

    int updateByPrimaryKey(OrderPlan record);

    OrderPlan findOrderPlan(@Param("orderId") Long orderId);
}
