package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.MerchantKey;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【merchant_key(接入商户密钥配置)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.MerchantKey
*/
public interface MerchantKeyMapper {

    int deleteByPrimaryKey(Long id);

    int insert(MerchantKey record);

    int insertSelective(MerchantKey record);

    MerchantKey selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(MerchantKey record);

    int updateByPrimaryKey(MerchantKey record);

    MerchantKey findMerchantKeyByMerchantId(@Param("merchantId") String merchantId);
}
