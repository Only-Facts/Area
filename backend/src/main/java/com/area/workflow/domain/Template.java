package com.area.workflow.domain;

import com.area.workflow.domain.exception.InvalidWorkflowException;
import com.area.workflow.domain.exception.UnresolvedValueException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Template {
  private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{(.*?)}}");
  private static final Pattern REFERENCE = Pattern.compile("\\s*([a-z][a-z0-9_]*(?:\\.[a-z][a-z0-9_]*)?)\\s*");
  private static final Pattern SINGLE = Pattern.compile("\\{\\{" + REFERENCE.pattern() + "}}");

  private Template() {
  }

  public static List<String> references(String template) {
    List<String> references = new ArrayList<>();
    Matcher matcher = PLACEHOLDER.matcher(template);
    while (matcher.find()) {
      Matcher reference = REFERENCE.matcher(matcher.group(1));
      if (!reference.matches()) {
        throw new InvalidWorkflowException("Invalid reference {{" + matcher.group(1) + "}}");
      }
      references.add(reference.group(1));
    }
    if (PLACEHOLDER.matcher(template).replaceAll("").contains("{{")) {
      throw new InvalidWorkflowException("Unclosed reference in " + template);
    }
    return references;
  }

  public static Optional<String> singleReference(String template) {
    Matcher matcher = SINGLE.matcher(template);
    return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
  }

  public static String render(String template, Map<String, String> values) {
    return PLACEHOLDER.matcher(template).replaceAll(match -> {
      String reference = match.group(1).trim();
      String value = values.get(reference);
      if (value == null) {
        throw new UnresolvedValueException("Missing value for {{" + reference + "}}");
      }
      return Matcher.quoteReplacement(value);
    });
  }
}
