package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OriginVariantAttribute;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【variant_attribute(售卖产品变体属性)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.VariantAttribute
*/
public interface OriginVariantAttributeMapper {

    int deleteByPrimaryKey(@Param("variantCode")String variantCode, @Param("code")String code);

    int insert(OriginVariantAttribute record);

    int insertSelective(OriginVariantAttribute record);

    OriginVariantAttribute selectByPrimaryKey(@Param("variantCode")String variantCode, @Param("code")String code);

    int updateByPrimaryKeySelective(OriginVariantAttribute record);

    int updateByPrimaryKey(OriginVariantAttribute record);


    void saveBatch(List<OriginVariantAttribute> originVariantAttributeList);

    List<OriginVariantAttribute> listByVariantCode(@Param("variantCode")String variantCode);
}
