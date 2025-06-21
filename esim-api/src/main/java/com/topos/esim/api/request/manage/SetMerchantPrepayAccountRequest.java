package com.topos.esim.api.request.manage;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class SetMerchantPrepayAccountRequest {

    @Schema(description = "商户预付费账户列表 ")
    @NotEmpty()
    private List<MerchantPrepayAccountRequest> merchantPrepayAccountRequestList;


}
