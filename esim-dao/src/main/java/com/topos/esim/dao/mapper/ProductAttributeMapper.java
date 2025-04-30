package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.ProductAttribute;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product_attribute(产品属性)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.ProductAttribute
*/
public interface ProductAttributeMapper {

    int deleteByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int insert(ProductAttribute record);

    int insertSelective(ProductAttribute record);

    ProductAttribute selectByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int updateByPrimaryKeySelective(ProductAttribute record);

    int updateByPrimaryKey(ProductAttribute record);

    void saveBatch(List<ProductAttribute> productAttributeList);

    List<ProductAttribute> listByProductCode(@Param("productCode")String productCode);
}
