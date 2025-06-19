package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OrderQrcode;
import com.topos.esim.dao.entity.Orders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【order_qrcode(订单的ESIM卡的激活二维码)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.OrderQrcode
*/
public interface OrderQrcodeMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OrderQrcode record);

    int insertSelective(OrderQrcode record);

    OrderQrcode selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OrderQrcode record);

    int updateByPrimaryKey(OrderQrcode record);

    OrderQrcode findOrderQrcodeByOrderId(@Param("orderId") Long orderId);

    void saveOrderQrCode(@Param("orderQrcodeList") List<OrderQrcode> orderQrcodeList);

    Orders findByCreateTxHash(@Param("createTxHash") String createTxHash);
}
