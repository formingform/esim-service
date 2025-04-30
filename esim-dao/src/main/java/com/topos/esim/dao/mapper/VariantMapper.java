package com.topos.esim.dao.mapper;


import com.topos.esim.dao.entity.ProductPrice;
import com.topos.esim.dao.entity.Variant;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【variant(售卖产品变体)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.Variant
*/
public interface VariantMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Variant record);

    int insertSelective(Variant record);

    Variant selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Variant record);

    int updateByPrimaryKey(Variant record);

    void saveBatch(List<Variant> variantList);

    List<Variant> listByProductCode(@Param("productCode") String productCode);

    Variant findByVariantCode(@Param("variantCode") String variantCode);

    void saveVariantPrice(List<ProductPrice> productPriceList);
}
