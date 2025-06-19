package com.topos.esim.service.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class QrCodePojo {
    @Schema(description = " esim卡激活信息", example = "LPA:1$SECSMSMINIAPP.EASTCOMPEACE.COM$5C330855515E4E71912FCBBA7ECFF85")
    private String   qrcodeContent;

    @Schema(description = " 激活信息的有效期（0时区）")
    private String validTime;


    public static QrCodePojo convert(String qrcodeContent, String validTime) {
        /*if(StringUtils.isAnyEmpty(qrcodeContent, validTime)) {
            return null;
        }*/
        QrCodePojo pojo = new QrCodePojo();
        pojo.setQrcodeContent(qrcodeContent);
        pojo.setValidTime(validTime);
        return pojo;

    }

    public static QrCodePojo convert(com.topos.esim.dao.entity.OrderQrcode orderQrcodeEntity) {
        if(orderQrcodeEntity == null) {
            return null;
        }
        QrCodePojo pojo = new QrCodePojo();
        pojo.setQrcodeContent(orderQrcodeEntity.getQrcodeContent());
        pojo.setValidTime(orderQrcodeEntity.getValidTime());

        return pojo;

    }
}
