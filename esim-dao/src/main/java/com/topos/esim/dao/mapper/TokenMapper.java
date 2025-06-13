package com.topos.esim.dao.mapper;

import com.topos.esim.common.enums.PayCurrency;
import com.topos.esim.dao.entity.Token;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【token(充值合约支持的token配置表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.Token
*/
public interface TokenMapper {

    int deleteByPrimaryKey(Integer id);

    int insert(Token record);

    int insertSelective(Token record);

    Token selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Token record);

    int updateByPrimaryKey(Token record);

    Token findToken(@Param("networkId") int networkId, @Param("payCurrency")PayCurrency payCurrency);
}
