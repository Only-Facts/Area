package com.area.workflow.persistence;

import com.area.workflow.domain.Step;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.databind.json.JsonMapper;

@Converter
public class StepConverter implements AttributeConverter<Step, String> {
  static final JsonMapper JSON = JsonMapper.builder().build();

  @Override
  public String convertToDatabaseColumn(Step step) {
    return JSON.writeValueAsString(step);
  }

  @Override
  public Step convertToEntityAttribute(String value) {
    return JSON.readValue(value, Step.class);
  }
}
