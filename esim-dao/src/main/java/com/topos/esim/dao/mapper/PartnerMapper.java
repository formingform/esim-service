package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Partner;

/**
* @author joey
* @description 针对表【partner(业务合作渠道商)】的数据库操作Mapper
* @createDate 2025-04-18 15:45:10
* @Entity com.topos.esim.dao.entity.Partner
*/
public interface PartnerMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Partner record);

    int insertSelective(Partner record);

    Partner selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Partner record);

    int updateByPrimaryKey(Partner record);

}
