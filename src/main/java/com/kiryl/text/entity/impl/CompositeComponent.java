package com.kiryl.text.entity.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositeComponent implements TextComponent {
  private final ComponentType type;
  private final List<TextComponent> children;
  private final String separator;

  public CompositeComponent(ComponentType type) {
    this.type = type;
    this.children = new ArrayList<>();
    this.separator = "";
  }

  public CompositeComponent(ComponentType type, String separator) {
    this.type = type;
    this.children = new ArrayList<>();
    this.separator = separator;
  }

  public void addChild(TextComponent child) {
    this.children.add(child);
  }

  @Override
  public ComponentType getType() {
    return this.type;
  }

  @Override
  public String getSourceText() {
    StringBuilder builder = new StringBuilder();
    for (TextComponent child : children) {
      builder.append(child.getSourceText());
    }
    builder.append(separator);
    return builder.toString();
  }

  @Override
  public List<TextComponent> getChildren() {
    return Collections.unmodifiableList(children);
  }
}
