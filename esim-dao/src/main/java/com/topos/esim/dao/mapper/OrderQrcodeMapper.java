package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OrderQrcode;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【order_qrcode(购买的套餐的激活二维码)】的数据库操作Mapper
* @createDate 2025-04-29 16:08:32
* @Entity com.topos.esim.dao.entity.OrderQrcode
*/
public interface OrderQrcodeMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OrderQrcode record);

    int insertSelective(OrderQrcode record);

    OrderQrcode selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OrderQrcode record);

    int updateByPrimaryKey(OrderQrcode record);

    void saveOrderQrCode(@Param("orderQrcodeList") List<OrderQrcode> orderQrcodeList);
}
