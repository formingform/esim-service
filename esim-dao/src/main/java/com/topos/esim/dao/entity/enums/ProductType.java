package com.topos.esim.dao.entity.enums;

import lombok.Getter;

public enum ProductType {

    /**
     * 产品类别, OTA卡 ota-card, eSim卡 esim-card, OTA套餐 data, eSim套餐 esim, 延长卡的有效期 effective_date
     */

    OTA_CARD("ota-card"), ESIM_CARD("esim-card"), OTA("data"), ESIM("esim"), EXTEND_CARD_PERIOD("effective_date");

    @Getter
    private String type;

    ProductType(String type) {
        this.type = type;
    }



    public String toString(){
        return type;
    }

}
