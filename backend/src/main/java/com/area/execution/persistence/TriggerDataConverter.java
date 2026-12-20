package com.area.execution.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Map;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class TriggerDataConverter implements AttributeConverter<Map<String, String>, String> {
  private static final JsonMapper JSON = JsonMapper.builder().build();
  private static final TypeReference<Map<String, String>> TYPE = new TypeReference<>() {};

  @Override
  public String convertToDatabaseColumn(Map<String, String> data) {
    return JSON.writeValueAsString(data);
  }

  @Override
  public Map<String, String> convertToEntityAttribute(String value) {
    return JSON.readValue(value, TYPE);
  }
}
