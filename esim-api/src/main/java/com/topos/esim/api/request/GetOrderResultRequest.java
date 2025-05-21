package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.google.common.primitives.Longs;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class GetOrderResultRequest {

    @NotEmpty(message = "order id cannot be empty")
    @Schema(description = "订单ID列表", example = "[1,2,3], 签名数据组成：1+\",\"+2+\",\"+3")
    private List<Long> order_id;

    @JSONField(serialize = false)
    public String getPlainText(){
        return order_id.stream().map(String::valueOf).collect(Collectors.joining(","));

        //return String.valueOf(order_id);
    }
}
