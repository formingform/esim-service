package com.topos.esim.common.enums;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class PayCurrencyDeserializer extends JsonDeserializer<PayCurrency> {
    @Override
    public PayCurrency deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        final String value = jsonParser.getValueAsString();
        return PayCurrency.get(value).orElse(null);
    }
}
