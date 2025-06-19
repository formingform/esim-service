package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.KmsAccount;

import java.util.List;

/**
* @author joey
* @description 针对表【kms_account(KMS账户表)】的数据库操作Mapper
* @createDate 2025-06-18 17:48:09
* @Entity com.topos.esim.dao.entity.KmsAccount
*/
public interface KmsAccountMapper {

    int deleteByPrimaryKey(Long id);

    int insert(KmsAccount record);

    int insertSelective(KmsAccount record);

    KmsAccount selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(KmsAccount record);

    int updateByPrimaryKey(KmsAccount record);

    List<KmsAccount> listAll();

}
