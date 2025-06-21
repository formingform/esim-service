package com.topos.esim.dao.mapper;

import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.MerchantPrepayAccount;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【merchant_prepay_account(商户的预付费账户)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.MerchantPrepayAccount
*/
public interface MerchantPrepayAccountMapper {

    int deleteByPrimaryKey(Long id);

    int insert(MerchantPrepayAccount record);

    int insertSelective(MerchantPrepayAccount record);

    MerchantPrepayAccount selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(MerchantPrepayAccount record);

    int updateByPrimaryKey(MerchantPrepayAccount record);

    MerchantPrepayAccount findMerchantPrepayAccount(@Param("merchantId") String merchantId, @Param("networkId") int networkId, @Param("payCurrency")PayCurrency payCurrency);

    MerchantPrepayAccount findMerchantPrepayAccountByTokenId(@Param("merchantId") String merchantId, @Param("tokenId") int tokenId);
}
