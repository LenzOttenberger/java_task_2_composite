package com.kiryl.text.entity;

import java.util.List;

public interface TextComponent {
  ComponentType getType();

  String getSourceText();

  List<TextComponent> getChildren();
}
