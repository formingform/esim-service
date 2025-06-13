package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Country;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【country(国家表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:31
* @Entity com.topos.esim.dao.entity.Country
*/
public interface CountryMapper {

    int deleteByPrimaryKey(Integer id);

    int insert(Country record);

    int insertSelective(Country record);

    Country selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Country record);

    int updateByPrimaryKey(Country record);

    List<Country> listCountryByMerchantId(@Param("merchantId") String merchantId);

    int listCountryByMerchantIdCount(@Param("merchantId")String merchantId);

    List<Country>  listCountryByCountryCode(String... countryCode);
}
