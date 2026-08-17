package com.kiryl.text.entity.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;

import java.util.Collections;
import java.util.List;

public class LeafComponent implements TextComponent {
  private final char value;
  private final String separator;

  public LeafComponent(char value) {
    this.value = value;
    this.separator = "";
  }

  public LeafComponent(char value, String separator) {
    this.value = value;
    this.separator = separator;
  }

  public char getValue() {
    return value;
  }

  @Override
  public ComponentType getType() {
    return ComponentType.SYMBOL;
  }

  @Override
  public String getSourceText() {
    return value + separator;
  }

  @Override
  public List<TextComponent> getChildren() {
    return Collections.emptyList();
  }
}
