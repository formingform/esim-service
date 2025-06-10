package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OriginProductAttribute;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product_attribute(产品属性)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.ProductAttribute
*/
public interface OriginProductAttributeMapper {

    int deleteByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int insert(OriginProductAttribute record);

    int insertSelective(OriginProductAttribute record);

    OriginProductAttribute selectByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int updateByPrimaryKeySelective(OriginProductAttribute record);

    int updateByPrimaryKey(OriginProductAttribute record);

    void saveBatch(List<OriginProductAttribute> originProductAttributeList);

    List<OriginProductAttribute> listByProductCode(@Param("productCode")String productCode);
}
