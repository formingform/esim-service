package com.topos.esim.service.openapi.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class RedundantResponse {
    @Schema(name = "status", description = "ok 表示调用成功, error 表示调用失败")
    private String status;


    @Schema(name = "result")
    private String result;
}
