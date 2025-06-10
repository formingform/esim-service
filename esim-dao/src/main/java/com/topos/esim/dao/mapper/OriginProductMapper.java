package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.OriginProduct;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product(产品)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.Product
*/
public interface OriginProductMapper {

    int deleteByPrimaryKey(Long id);

    int insert(OriginProduct record);

    int insertSelective(OriginProduct record);

    OriginProduct selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(OriginProduct record);

    int updateByPrimaryKey(OriginProduct record);

    void saveBatch(List<OriginProduct> originProductList);


    int listAllCount();


    //List<Product> listAll(@Param("productTypeList")List<String> productTypeList);
    List<OriginProduct> listAll();

    //List<Product> listByCountryIso(@Param("countryIso") String countryIso, @Param("productTypeList")List<String> productTypeList);
    List<OriginProduct> listByCountryIso(@Param("countryIso") String countryIso);
}
