package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class GetBalanceRequest {

    @NotEmpty(message = "address cannot be empty")
    @Schema(description = "账户地址", example = "0xD8Ce06e334844b4dDf9CCadF284903663c8bd805")
    private String address;

    @JSONField(serialize = false)
    public String getPlainText(){
        return address;
    }

}
