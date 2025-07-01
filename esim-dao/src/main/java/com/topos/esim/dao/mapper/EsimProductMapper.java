package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.EsimProduct;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【esim_product(商品表，如以后需临售其他类型商品，则另外建立相应表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.EsimProduct
*/
public interface EsimProductMapper {

    int deleteByPrimaryKey(Long id);

    int insert(EsimProduct record);

    int insertSelective(EsimProduct record);

    EsimProduct selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(EsimProduct record);

    int updateByPrimaryKey(EsimProduct record);


    void saveBatch(@Param("esimProductList")List<EsimProduct> esimProductList);

    EsimProduct findEsimProductByProductCode(@Param("productCode")String productCode);

    void updateSupplyPrice(@Param("esimProductList")List<EsimProduct> esimProductList);


    List<EsimProduct> listByOffShelve(@Param("offShelve")boolean offShelve);

    void offShelveVariant(@Param("variantCodeList")List<String> variants);
}
