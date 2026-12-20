package com.area.workflow.persistence;

import com.area.workflow.domain.Step;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.List;
import tools.jackson.core.type.TypeReference;

@Converter
public class StepListConverter implements AttributeConverter<List<Step>, String> {
  private static final TypeReference<List<Step>> TYPE = new TypeReference<>() {};

  @Override
  public String convertToDatabaseColumn(List<Step> steps) {
    return StepConverter.JSON.writeValueAsString(steps);
  }

  @Override
  public List<Step> convertToEntityAttribute(String value) {
    return StepConverter.JSON.readValue(value, TYPE);
  }
}
