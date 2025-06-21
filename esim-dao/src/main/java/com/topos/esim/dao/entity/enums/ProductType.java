package com.topos.esim.dao.entity.enums;

import lombok.Getter;

public enum ProductType {

    ESIM("esim"),

    DATA("data");

    @Getter
    private String type;

    ProductType(String type) {
        this.type = type;
    }



    public String toString(){
        return type;
    }

}
