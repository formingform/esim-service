package com.topos.esim.service.kms;

import lombok.Data;


/**
 * @author Administrator
 */
@Data
public class KmsResponse {
    /**
     * 签名结果状态
     */
    private Status status;

    /**
     * 失败原因
     */
    private String errMsg;

    /**
     * 签名信息
     */
    private String signature;

    public enum Status {
        /**
         * 签名成功
         */
        SUCCESS,

        /**
         * 签名失败
         */
        FAILED,

        /**
         * 签名异常
         */
        EXCEPTION
    }
}
