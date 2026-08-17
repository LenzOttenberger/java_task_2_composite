package com.kiryl.text.util;

import com.kiryl.text.entity.TextComponent;

public final class LexemeTextExtractor {

  private LexemeTextExtractor() {}

  public static String getRawText(TextComponent lexeme) {
    StringBuilder builder = new StringBuilder();
    for (TextComponent symbol : lexeme.getChildren()) {
      builder.append(symbol.getSourceText());
    }
    return builder.toString();
  }
}
