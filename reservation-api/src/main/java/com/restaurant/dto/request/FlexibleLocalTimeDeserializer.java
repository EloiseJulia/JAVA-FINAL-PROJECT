package com.restaurant.dto.request;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FlexibleLocalTimeDeserializer extends JsonDeserializer<LocalTime> {

    private static final DateTimeFormatter[] FORMATS = new DateTimeFormatter[] {
            DateTimeFormatter.ofPattern("HH:mm:ss"),
            DateTimeFormatter.ofPattern("HH:mm")
    };

    @Override
    public LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        String text = p.getText();
        if (text == null || text.isBlank()) return null;
        text = text.trim();
        for (DateTimeFormatter fmt : FORMATS) {
            try {
                return LocalTime.parse(text, fmt);
            } catch (DateTimeParseException ignored) {
            }
        }
        // fallback to ISO_LOCAL_TIME parse which may accept seconds fraction
        try {
            return LocalTime.parse(text);
        } catch (DateTimeParseException ex) {
            throw ctxt.weirdStringException(text, LocalTime.class, "Unparseable time. Expected formats: HH:mm or HH:mm:ss");
        }
    }
}
