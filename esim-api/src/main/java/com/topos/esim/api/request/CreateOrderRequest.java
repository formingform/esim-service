package com.topos.esim.api.request;

import com.alibaba.fastjson2.annotation.JSONField;
import com.topos.esim.common.pojo.PurchaseVariant;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotEmpty(message = "country_iso cannot be empty")
    @Schema(description = "国家ISO编码", example = "CN")
    private String country_iso;

    @NotEmpty(message = "variantList cannot be empty")
    @Schema(description = "订购的产品变体列表，签名数据组成：variant_code+quantity", example = "")
    private List<PurchaseVariant> variant_list;

    @Schema(description = "受益人账户地址,用于交易所等渠道的预付费充值场景;如果是TopWallet接入,则为空", example = "0x00012")
    private String beneficial_account;

    //TopWallet请求时，要准备的receiveAuthorization
    @Schema(description = "调用EIP3009协议合约中的transferWithAuthorization(...)的授权签名, 需要TopWallet准备此签名;如果是渠道预付费充值,则为空", example = "0x00012")
    private String receive_authorization;

    @JSONField(serialize = false)
    public String getPlainText(){
        StringBuilder variantText = new StringBuilder();
        for (PurchaseVariant variant : variant_list){
            variantText.append(variant.getPlainText());
        }

        return country_iso + beneficial_account +
                variantText +
                StringUtils.trimToEmpty(receive_authorization);
    }
}
