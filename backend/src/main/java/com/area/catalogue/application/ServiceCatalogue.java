package com.area.catalogue.application;

import com.area.catalogue.domain.StepKind;
import com.area.catalogue.domain.exception.InvalidStepException;
import com.area.integration.domain.Field;
import com.area.integration.domain.FieldType;
import com.area.integration.domain.Operation;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ServiceCatalogue {
  private static final int MAX_VALUE_LENGTH = 2000;
  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
  private final Map<String, ServiceProvider> providers;
  private final List<ServiceDefinition> definitions;

  public ServiceCatalogue(List<ServiceProvider> providers) {
    this.providers = providers.stream().collect(Collectors.toMap(
      provider -> provider.definition().name(), Function.identity(),
      (first, second) -> {
        throw new IllegalStateException("Duplicate service definition: " + first.definition().name());
      }));
    this.definitions = providers.stream().map(ServiceProvider::definition)
      .sorted(Comparator.comparing(ServiceDefinition::name)).toList();
  }

  public List<ServiceDefinition> definitions() {
    return definitions;
  }

  public Optional<ServiceProvider> provider(String service) {
    return Optional.ofNullable(providers.get(service));
  }

  public ServiceDefinition definition(String service) {
    return provider(service).map(ServiceProvider::definition)
      .orElseThrow(() -> new InvalidStepException("Unknown service " + service));
  }

  public Operation operation(StepKind kind, String service, String operationName) {
    ServiceDefinition definition = definition(service);
    return (kind == StepKind.ACTION ? definition.action(operationName) : definition.reaction(operationName))
      .orElseThrow(() -> new InvalidStepException(
        "Unknown " + kind.name().toLowerCase() + " " + service + "." + operationName));
  }

  public Map<String, String> validate(StepKind kind, String service, String operationName, Map<String, String> params) {
    Operation operation = operation(kind, service, operationName);
    Map<String, String> values = params == null ? Map.of() : params;
    for (String key : values.keySet()) {
      if (operation.fields().stream().noneMatch(field -> field.name().equals(key))) {
        throw new InvalidStepException("Unknown parameter " + key);
      }
    }
    Map<String, String> cleaned = new LinkedHashMap<>();
    for (Field field : operation.fields()) {
      String value = clean(field, values.get(field.name()));
      if (value == null) {
        continue;
      }
      if (!(kind == StepKind.REACTION && value.contains("{{"))) {
        check(field, value);
      }
      cleaned.put(field.name(), value);
    }
    return cleaned;
  }

  public void validateResolved(String service, String reaction, Map<String, String> params) {
    for (Field field : operation(StepKind.REACTION, service, reaction).fields()) {
      String value = clean(field, params.get(field.name()));
      if (value != null) {
        check(field, value);
      }
    }
  }

  private static String clean(Field field, String value) {
    if (value == null || value.isBlank()) {
      if (field.required()) {
        throw new InvalidStepException(field.label() + " is required");
      }
      return null;
    }
    String trimmed = value.trim();
    if (trimmed.length() > MAX_VALUE_LENGTH) {
      throw new InvalidStepException(field.label() + " is too long");
    }
    return trimmed;
  }

  private static void check(Field field, String value) {
    if (field.pattern() != null && !value.matches(field.pattern())) {
      throw new InvalidStepException(field.label() + " has an invalid format");
    }
    if (field.type() == FieldType.NUMBER) {
      double number;
      try {
        number = Double.parseDouble(value);
      } catch (NumberFormatException exception) {
        throw new InvalidStepException(field.label() + " must be a number");
      }
      if (!Double.isFinite(number) || number < field.min() || number > field.max()) {
        String range = format(field.min()) + " and " + format(field.max());
        throw new InvalidStepException(field.label() + " must be between " + range);
      }
    }
    if (field.type() == FieldType.TIME) {
      try {
        LocalTime.parse(value, TIME);
      } catch (DateTimeParseException exception) {
        throw new InvalidStepException(field.label() + " must use HH:mm");
      }
    }
  }

  private static String format(double value) {
    return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
  }
}
