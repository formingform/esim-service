package com.topos.esim.dao.entity;

import java.util.Date;
import lombok.Data;

/**
 * chain_transaction
 */
@Data
public class ChainTransaction {
    /**
    * ID
    */
    private Long id;

    /**
    * 合约地址
    */
    private String contract;

    /**
    * 合约方法：create / complete / cancel
    */
    private String method;

    /**
    * 交易hash
    */
    private String txHash;

    /**
    * 交易结果。SUCCESS, FAIL, 空表示尚未获得交易回执
    */
    private Status status;

    /**
    * 状态描述，比如失败原因
    */
    private String statusDesc;

    /**
    * 创建时间
    */
    private Date createTime;

    /**
    * 更新时间
    */
    private Date updateTime;



    public enum Status {
        UNKNOWN,
        SUCCESS,
        FAIL
    }
}