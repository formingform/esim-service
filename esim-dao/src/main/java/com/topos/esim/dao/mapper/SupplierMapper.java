package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Supplier;
import org.apache.ibatis.annotations.Param;

/**
* @author joey
* @description 针对表【supplier(供应商表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.Supplier
*/
public interface SupplierMapper {

    int deleteByPrimaryKey(Integer id);

    int insert(Supplier record);

    int insertSelective(Supplier record);

    Supplier selectByPrimaryKey(Integer id);

    int updateByPrimaryKeySelective(Supplier record);

    int updateByPrimaryKey(Supplier record);

    Supplier findSupplierByCallbackAccessId(@Param("callbackAccessId") String callbackAccessId);

    Supplier findBySupplierName(@Param("supplierName")String supplierName);
}
