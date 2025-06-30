package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.MerchantProduct;
import com.topos.esim.dao.entity.RichMerchantProduct;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
* @author joey
* @description 针对表【merchant_product(商户的上架商品表，确定每个商户能售卖的商品；加入product_type，是为了以后方便扩展其他类型商品)】的数据库操作Mapper
* @createDate 2025-06-10 15:14:30
* @Entity com.topos.esim.dao.entity.MerchantProduct
*/
public interface MerchantProductMapper {

    int deleteByPrimaryKey(Long id);

    int insert(MerchantProduct record);

    int insertSelective(MerchantProduct record);

    MerchantProduct selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(MerchantProduct record);

    int updateByPrimaryKey(MerchantProduct record);

    MerchantProduct findMerchantProductByMerchantIdAndProductCode(@Param("merchantId") String merchantId, @Param("productCode") String productCode);


    List<RichMerchantProduct> listRichMerchantProductByMerchantIdBest(@Param("merchantId")String merchantId, @Param("countryCode")String countryCode, @Param("startRowNo")int startRowNo, @Param("pageSize")int pageSize);


    List<RichMerchantProduct> listRichMerchantProductByMerchantIdBetter(@Param("merchantId")String merchantId, @Param("countryCode")String countryCode, @Param("startRowNo")int startRowNo, @Param("pageSize")int pageSize);

    List<MerchantProduct> listMerchantProductByMerchantId(@Param("merchantId")String merchantId, @Param("countryCode")String countryCode, @Param("startRowNo")int startRowNo, @Param("pageSize")int pageSize);
    int listMerchantProductByMerchantIdCount(@Param("merchantId")String merchantId, @Param("countryCode")String countryCode);

    List<Map<String, Object>> listMerchantProductSummaryByMerchantId(@Param("merchantId") String merchantId);

    void putOnMerchantProduct(@Param("merchantProductList")List<MerchantProduct> merchantProductList);

    void updateOffShelveByMerchantId(@Param("merchantId")String merchantId,@Param("offShelve") boolean offShelve);
}
