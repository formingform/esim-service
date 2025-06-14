package com.topos.esim.common.enums;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.util.Arrays;
import java.util.Optional;

@JsonDeserialize(using = PayCurrencyDeserializer.class)
public enum PayCurrency {
    USDC("USDC"), USDT("USDT");

    public final String value;
    PayCurrency(String value) {
        this.value = value;
    }

    public String toString(){
        return value;
    }

    public String value() {
        return this.value;
    }

    public static Optional<PayCurrency> get(String value) {
        return Arrays.stream(PayCurrency.values())
                .filter(env -> env.value.equals(value))
                .findFirst();
    }
}