package com.kiryl.text.util;

import com.kiryl.text.entity.TextComponent;

import java.util.ArrayList;
import java.util.List;

public final class SentenceCollector {
  private SentenceCollector() {}

  public static List<TextComponent> collectSentences(TextComponent text) {
    List<TextComponent> sentences = new ArrayList<>();
    for (TextComponent paragraph : text.getChildren()) {
      sentences.addAll(paragraph.getChildren());
    }
    return sentences;
  }
}
