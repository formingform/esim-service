package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Supplier;

/**
* @author joey
* @description 针对表【supplier(供应商表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.Supplier
*/
public interface SupplierMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Supplier record);

    int insertSelective(Supplier record);

    Supplier selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Supplier record);

    int updateByPrimaryKey(Supplier record);

}
