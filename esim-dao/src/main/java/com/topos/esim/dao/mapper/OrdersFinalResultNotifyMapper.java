package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OrdersFinalResultNotify;

/**
* @author joey
* @description 针对表【orders_final_result_notify(订单状态通知记录表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.OrdersFinalResultNotify
*/
public interface OrdersFinalResultNotifyMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OrdersFinalResultNotify record);

    int insertSelective(OrdersFinalResultNotify record);

    OrdersFinalResultNotify selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OrdersFinalResultNotify record);

    int updateByPrimaryKey(OrdersFinalResultNotify record);

}
