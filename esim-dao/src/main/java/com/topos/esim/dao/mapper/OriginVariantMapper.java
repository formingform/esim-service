package com.topos.esim.dao.mapper;


import com.topos.esim.dao.entity.OriginVariant;
import com.topos.esim.dao.entity.OriginVariantPrice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【variant(售卖产品变体)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.Variant
*/
public interface OriginVariantMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OriginVariant record);

    int insertSelective(OriginVariant record);

    OriginVariant selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OriginVariant record);

    int updateByPrimaryKey(OriginVariant record);

    void saveBatch(List<OriginVariant> originVariantList);

    List<OriginVariant> listByProductCode(@Param("productCode") String productCode);

    OriginVariant findByVariantCode(@Param("variantCode") String variantCode);

    void updateVariantSupplyPrice(@Param("originVariantPriceList")List<OriginVariantPrice> originVariantPriceList);

    void offShelveVariant(@Param("variantCodeList") List<String> variants);
}
