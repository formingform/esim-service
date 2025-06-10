package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OriginProductParameter;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product_parameter(产品参数)】的数据库操作Mapper
* @createDate 2025-04-24 15:08:48
* @Entity com.topos.esim.dao.entity.ProductParameter
*/
public interface OriginProductParameterMapper {

    int deleteByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int insert(OriginProductParameter record);

    int insertSelective(OriginProductParameter record);

    OriginProductParameter selectByPrimaryKey(@Param("productCode")String productCode, @Param("code")String code);

    int updateByPrimaryKeySelective(OriginProductParameter record);

    int updateByPrimaryKey(OriginProductParameter record);

    void saveBatch(List<OriginProductParameter> originProductParameterList);

    List<OriginProductParameter> listByProductCode(@Param("productCode") String productCode);
}
