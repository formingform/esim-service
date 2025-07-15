package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.ChainTransaction;
import com.topos.esim.dao.entity.KmsAccount;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChainTransactionMapper {
    int deleteByPrimaryKey(Integer id);

    int insert(ChainTransaction record);

    ChainTransaction selectByPrimaryKey(Integer id);

    int updateByPrimaryKey(ChainTransaction record);

    void insertBatch(@Param("chainTransactionList") List<ChainTransaction> chainTransactionList);

    List<ChainTransaction> listNoResult();

    int updateByTxHash(ChainTransaction chainTransaction);
}