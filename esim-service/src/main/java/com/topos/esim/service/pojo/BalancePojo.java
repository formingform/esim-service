package com.topos.esim.service.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class BalancePojo {

    @Schema(description = "余额")
    private String balance;

    public static BalancePojo convert(String balance) {
        if(balance == null) {
            return null;
        }

        BalancePojo pojo = new BalancePojo();
        pojo.setBalance(balance);

        return pojo;

    }
}
