package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Country;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【country(国家表)】的数据库操作Mapper
* @createDate 2025-04-24 11:54:59
* @Entity com.topos.esim.dao.entity.Country
*/
public interface CountryMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Country record);

    int insertSelective(Country record);

    Country selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Country record);

    int updateByPrimaryKey(Country record);

    List<Country> listByAreaId(@Param("areaId") Integer id);
}
