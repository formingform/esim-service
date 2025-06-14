package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Country;
import com.topos.esim.dao.entity.ProductCountry;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product_country(商品国家关系表)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.ProductCountry
*/
public interface ProductCountryMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ProductCountry record);

    int insertSelective(ProductCountry record);

    ProductCountry selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ProductCountry record);

    int updateByPrimaryKey(ProductCountry record);

    //List<ProductCountry> listProductCountryByProductId(@Param("productId") Long productId);

    List<ProductCountry> listProductCountryByOriginProductCode(@Param("originProductCode")  String originProductCode);

    void saveBatch(@Param("productCountryList") List<ProductCountry> productCountryList);
}
