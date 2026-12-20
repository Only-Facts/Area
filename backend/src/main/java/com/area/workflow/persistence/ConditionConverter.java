package com.area.workflow.persistence;

import com.area.workflow.domain.Condition;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConditionConverter implements AttributeConverter<Condition, String> {
  @Override
  public String convertToDatabaseColumn(Condition condition) {
    return condition == null ? null : StepConverter.JSON.writeValueAsString(condition);
  }

  @Override
  public Condition convertToEntityAttribute(String value) {
    return value == null ? null : StepConverter.JSON.readValue(value, Condition.class);
  }
}
