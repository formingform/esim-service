package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Product;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【product(产品)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.Product
*/
public interface ProductMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Product record);

    int insertSelective(Product record);

    Product selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Product record);

    int updateByPrimaryKey(Product record);

    void saveBatch(List<Product> productList);


    int listAllCount();


    //List<Product> listAll(@Param("productTypeList")List<String> productTypeList);
    List<Product> listAll();

    //List<Product> listByCountryIso(@Param("countryIso") String countryIso, @Param("productTypeList")List<String> productTypeList);
    List<Product> listByCountryIso(@Param("countryIso") String countryIso);
}
