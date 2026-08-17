package com.kiryl.text.task.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.task.TextTask;
import com.kiryl.text.util.SentenceCollector;

import java.util.List;

public class SortSentencesByLetterCountTask implements TextTask<List<TextComponent>> {

  private final char targetLetter;

  public SortSentencesByLetterCountTask(char targetLetter) {
    this.targetLetter = targetLetter;
  }

  @Override
  public List<TextComponent> execute(TextComponent text) {
    List<TextComponent> sentences = SentenceCollector.collectSentences(text);
    sentences.sort((s1, s2) -> Integer.compare(countLetter(s1), countLetter(s2)));
    return sentences;
  }

  private int countLetter(TextComponent sentence) {
    int count = 0;
    for (char c : sentence.getSourceText().toCharArray()) {
      if (Character.toLowerCase(c) == Character.toLowerCase(targetLetter)) {
        count++;
      }
    }
    return count;
  }
}
