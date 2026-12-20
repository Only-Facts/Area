package com.area.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.area.catalogue.application.ServiceCatalogue;
import com.area.catalogue.domain.StepKind;
import com.area.catalogue.domain.exception.InvalidStepException;
import com.area.integration.domain.Field;
import com.area.integration.domain.Operation;
import com.area.integration.domain.ServiceDefinition;
import com.area.integration.domain.ServiceProvider;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ServiceCatalogueTest {
  private static ServiceProvider provider(String name) {
    return () -> new ServiceDefinition(name, name, "", null,
      List.of(new Operation("tick", "Tick", List.of(Field.number("minutes", "Minutes", 1, 60),
        Field.time("at", "At")), List.of())),
      List.of(new Operation("say", "Say", List.of(Field.text("repo", "Repo", "\\w+/\\w+"),
        Field.number("count", "Count", 1, 5), Field.textarea("note", "Note", false)), List.of())));
  }

  private final ServiceCatalogue catalogue = new ServiceCatalogue(List.of(provider("b"), provider("a")));

  @Test
  void sortsDefinitionsAndRejectsDuplicates() {
    assertEquals(List.of("a", "b"), catalogue.definitions().stream().map(ServiceDefinition::name).toList());
    assertThrows(IllegalStateException.class, () -> new ServiceCatalogue(List.of(provider("a"), provider("a"))));
  }

  @Test
  void validatesAndTrimsParameters() {
    assertEquals(Map.of("minutes", "5", "at", "08:30"),
      catalogue.validate(StepKind.ACTION, "a", "tick", Map.of("minutes", " 5 ", "at", "08:30")));
    assertEquals(Map.of("repo", "me/repo", "count", "{{n}}"),
      catalogue.validate(StepKind.REACTION, "a", "say", Map.of("repo", "me/repo", "count", "{{n}}", "note", "")));
  }

  @Test
  void rejectsInvalidSteps() {
    assertThrows(InvalidStepException.class, () -> catalogue.validate(StepKind.ACTION, "c", "tick", Map.of()));
    assertThrows(InvalidStepException.class, () -> catalogue.validate(StepKind.ACTION, "a", "say", Map.of()));
    assertThrows(InvalidStepException.class,
      () -> catalogue.validate(StepKind.ACTION, "a", "tick", Map.of("minutes", "0", "at", "08:30")));
    assertThrows(InvalidStepException.class,
      () -> catalogue.validate(StepKind.ACTION, "a", "tick", Map.of("minutes", "{{x}}", "at", "08:30")));
    assertThrows(InvalidStepException.class,
      () -> catalogue.validate(StepKind.ACTION, "a", "tick", Map.of("minutes", "5", "at", "8h")));
    assertThrows(InvalidStepException.class,
      () -> catalogue.validate(StepKind.ACTION, "a", "tick", Map.of("minutes", "5", "at", "08:30", "x", "y")));
    assertThrows(InvalidStepException.class,
      () -> catalogue.validate(StepKind.REACTION, "a", "say", Map.of("repo", "bad", "count", "1")));
  }
}
