package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.VariantAttribute;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【variant_attribute(售卖产品变体属性)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.VariantAttribute
*/
public interface VariantAttributeMapper {

    int deleteByPrimaryKey(@Param("variantCode")String variantCode, @Param("code")String code);

    int insert(VariantAttribute record);

    int insertSelective(VariantAttribute record);

    VariantAttribute selectByPrimaryKey(@Param("variantCode")String variantCode, @Param("code")String code);

    int updateByPrimaryKeySelective(VariantAttribute record);

    int updateByPrimaryKey(VariantAttribute record);


    void saveBatch(List<VariantAttribute> variantAttributeList);

    List<VariantAttribute> listByVariantCode(@Param("variantCode")String variantCode);
}
