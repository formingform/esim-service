package com.topos.esim.api.request;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class ActionDeserializer extends JsonDeserializer<SyncData.Action> {
    @Override
    public SyncData.Action deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException, JacksonException {
        final String value = jsonParser.getValueAsString();
        return SyncData.Action.get(value).orElse(null);
    }
}
