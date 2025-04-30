package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.PartnerApi;

/**
* @author joey
* @description 针对表【partner_api(业务合作渠道商api)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.PartnerApi
*/
public interface PartnerApiMapper {

    int deleteByPrimaryKey(Long id);

    int insert(PartnerApi record);

    int insertSelective(PartnerApi record);

    PartnerApi selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(PartnerApi record);

    int updateByPrimaryKey(PartnerApi record);

}
