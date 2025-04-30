package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.ProductParameter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product_parameter(产品参数)】的数据库操作Mapper
* @createDate 2025-04-24 15:08:48
* @Entity com.topos.esim.dao.entity.ProductParameter
*/
public interface ProductParameterMapper {

    int deleteByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int insert(ProductParameter record);

    int insertSelective(ProductParameter record);

    ProductParameter selectByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int updateByPrimaryKeySelective(ProductParameter record);

    int updateByPrimaryKey(ProductParameter record);

    void saveBatch(List<ProductParameter> productParameterList);

    List<ProductParameter> listByProductCode(@Param("productCode") String productCode);
}
