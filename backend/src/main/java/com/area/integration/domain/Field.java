package com.area.integration.domain;

public record Field(
  String name,
  String label,
  FieldType type,
  boolean required,
  String pattern,
  Double min,
  Double max
) {
  public static Field text(String name, String label) {
    return new Field(name, label, FieldType.TEXT, true, null, null, null);
  }

  public static Field text(String name, String label, String pattern) {
    return new Field(name, label, FieldType.TEXT, true, pattern, null, null);
  }

  public static Field textarea(String name, String label, boolean required) {
    return new Field(name, label, FieldType.TEXTAREA, required, null, null, null);
  }

  public static Field number(String name, String label, double min, double max) {
    return new Field(name, label, FieldType.NUMBER, true, null, min, max);
  }

  public static Field time(String name, String label) {
    return new Field(name, label, FieldType.TIME, true, null, null, null);
  }
}
