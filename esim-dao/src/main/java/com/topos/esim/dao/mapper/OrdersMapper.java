package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Orders;

/**
* @author joey
* @description 针对表【orders(商品订单，一个订单一个ESIM商品，也就是一个套餐)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.Orders
*/
public interface OrdersMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Orders record);

    int insertSelective(Orders record);

    Orders selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Orders record);

    int updateByPrimaryKey(Orders record);

}
