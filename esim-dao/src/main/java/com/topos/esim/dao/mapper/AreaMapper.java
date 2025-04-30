package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Area;

import java.util.List;

/**
* @author joey
* @description 针对表【area(区域表)】的数据库操作Mapper
* @createDate 2025-04-24 11:54:59
* @Entity com.topos.esim.dao.entity.Area
*/
public interface AreaMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Area record);

    int insertSelective(Area record);

    Area selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Area record);

    int updateByPrimaryKey(Area record);

    List<Area> listAll();
}
