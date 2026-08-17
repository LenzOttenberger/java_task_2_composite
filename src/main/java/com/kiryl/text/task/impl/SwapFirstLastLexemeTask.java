package com.kiryl.text.task.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.task.TextTask;
import com.kiryl.text.util.LexemeTextExtractor;
import com.kiryl.text.util.SentenceCollector;

import java.util.ArrayList;
import java.util.List;

public class SwapFirstLastLexemeTask implements TextTask<List<String>> {

  @Override
  public List<String> execute(TextComponent text) {
    List<TextComponent> sentences = SentenceCollector.collectSentences(text);
    List<String> result = new ArrayList<>();

    for (TextComponent sentence : sentences) {
      result.add(swapFirstAndLastLexeme(sentence));
    }

    return result;
  }

  private String swapFirstAndLastLexeme(TextComponent sentence) {
    List<TextComponent> lexemes = sentence.getChildren();

    if (lexemes.size() <= 1) {
      return lexemes.isEmpty() ? "" : LexemeTextExtractor.getRawText(lexemes.get(0));
    }

    String firstRaw = LexemeTextExtractor.getRawText(lexemes.get(0));
    String lastRaw = LexemeTextExtractor.getRawText(lexemes.get(lexemes.size() - 1));

    StringBuilder swapped = new StringBuilder();

    for (int i = 0; i < lexemes.size(); i++) {
      TextComponent lexeme = lexemes.get(i);
      String rawText = LexemeTextExtractor.getRawText(lexeme);

      String rawToUse = rawText;
      if (i == 0) {
        rawToUse = lastRaw;
      } else if (i == lexemes.size() - 1) {
        rawToUse = firstRaw;
      }

      swapped.append(rawToUse);

      if (i < lexemes.size() - 1) {
        String fullText = lexeme.getSourceText();
        String ownSeparator = fullText.substring(rawText.length());
        swapped.append(ownSeparator);
      }
    }

    return swapped.toString();
  }
}
