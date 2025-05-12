package com.topos.esim.api.request;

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

    //TopWallet请求时，要准备的receiveAuthorization
    @Schema(description = "EIP3009的代收签名, 需要TopWallet准备此签名", example = "0x00012")
    private String receive_authorization;


    @Schema(description = "EIP3009的摘要，对此摘要签名，得到receive_authorization", example = "0x00012")
    private String digest_receive_authorization;


    public String getPlainText(){
        StringBuilder variantText = new StringBuilder();
        for (PurchaseVariant variant : variant_list){
            variantText.append(variant.getPlainText());
        }

        return country_iso +
                variantText +
                StringUtils.trimToEmpty(receive_authorization) +
                StringUtils.trimToEmpty(digest_receive_authorization);
    }
}
