package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class GetProductRequest {
    @Schema(title = "国家ISO代码", description = "国家ISO代码，如果没有输入，则代表查询所有国家的产品", example = "CN")
    private String country_iso;

    @JSONField(serialize = false)
    public String getPlainText() {
        return country_iso;
    }
}
