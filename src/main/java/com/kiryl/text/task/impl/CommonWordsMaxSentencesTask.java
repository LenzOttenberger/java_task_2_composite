package com.kiryl.text.task.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.task.TextTask;
import com.kiryl.text.util.LexemeTextExtractor;
import com.kiryl.text.util.SentenceCollector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CommonWordsMaxSentencesTask implements TextTask<Integer> {

  private static final int MIN_SENTENCES_FOR_COMMON_WORD = 2;

  @Override
  public Integer execute(TextComponent text) {
    List<TextComponent> sentences = SentenceCollector.collectSentences(text);

    Map<String, Set<TextComponent>> wordToSentences = new HashMap<>();

    for (TextComponent sentence : sentences) {
      Set<String> wordsInSentence = new HashSet<>();

      for (TextComponent lexeme : sentence.getChildren()) {
        wordsInSentence.add(LexemeTextExtractor.getRawText(lexeme));
      }

      for (String word : wordsInSentence) {
        wordToSentences.computeIfAbsent(word, k -> new HashSet<>()).add(sentence);
      }
    }

    int max = 0;
    for (Set<TextComponent> sentencesWithWord : wordToSentences.values()) {
      if (sentencesWithWord.size() >= MIN_SENTENCES_FOR_COMMON_WORD) {
        max = Math.max(max, sentencesWithWord.size());
      }
    }

    return max;
  }
}
