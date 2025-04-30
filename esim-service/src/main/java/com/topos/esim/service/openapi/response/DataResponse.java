package com.topos.esim.service.openapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回结果集
 *
 * @author javadog
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataResponse<T> {
    @Schema(name = "status", description = "ok 表示调用成功, error 表示调用失败")
    private String status;


    @Schema(name = "message", description = "错误信息")
    private String message;

    @Schema(name = "data", description = "返回数据")
    private T data;

}
