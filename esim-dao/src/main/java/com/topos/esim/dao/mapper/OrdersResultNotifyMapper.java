package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OrdersResultNotify;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【orders_result_notify(订单状态通知记录表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.OrdersResultNotify
*/
public interface OrdersResultNotifyMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OrdersResultNotify record);

    int insertSelective(OrdersResultNotify record);

    OrdersResultNotify selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OrdersResultNotify record);

    int updateByPrimaryKey(OrdersResultNotify record);


    void insertBatch(List<OrdersResultNotify> ordersResultNotifyList);

    void updateByOrderIdAndMaxNotifyId(@Param("orderId") Long orderId, @Param("maxNotifyId") Long maxNotifyId);
}
