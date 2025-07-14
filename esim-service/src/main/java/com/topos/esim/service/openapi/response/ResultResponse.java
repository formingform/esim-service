package com.topos.esim.service.openapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ResultResponse<T> {
    @Schema(name = "status", description = "ok 表示调用成功, error 表示调用失败")
    private String status;



    @Schema(name = "result", description = "返回数据")
    private T result;
}
