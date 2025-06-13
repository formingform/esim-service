package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
public class PagingRequest {

    @Schema(title = "页码", description = "从1开始", example = "1")
    @Min(value = 1)
    private int pageNo;

    @Schema(title = "页大小", description = "最小值1，最大值1000", example = "20")
    @Min(value = 1)
    @Max(value = 1000)
    private int pageSize;

    @JSONField(serialize = false, deserialize = false)
    public int getStartRowNo(){
        return (pageNo-1)*pageSize;
    }
}
