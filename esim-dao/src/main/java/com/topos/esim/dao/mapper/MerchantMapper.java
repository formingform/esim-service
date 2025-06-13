package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Merchant;

/**
* @author joey
* @description 针对表【merchant(接入商户表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.Merchant
*/
public interface MerchantMapper {

    int deleteByPrimaryKey(String merchantId);

    int insert(Merchant record);

    int insertSelective(Merchant record);

    Merchant selectByPrimaryKey(String merchantId);

    int updateByPrimaryKeySelective(Merchant record);

    int updateByPrimaryKey(Merchant record);

}
