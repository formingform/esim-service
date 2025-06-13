package com.topos.esim.common.enums;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.util.Arrays;
import java.util.Optional;

@JsonDeserialize(using = PayTypeDeserializer.class)
public enum PayType {
    PREPAY("PREPAY"),
    EIP3009("EIP3009");

    public final String value;
    PayType(String value) {
        this.value = value;
    }

    public String toString(){
        return value;
    }

    public String value() {
        return this.value;
    }

    public static Optional<PayType> get(String value) {
        return Arrays.stream(PayType.values())
                .filter(env -> env.value.equals(value))
                .findFirst();
    }
}