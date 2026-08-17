package com.kiryl.text.service;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.util.RegexConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public class TextStatisticsService {

  private static final Pattern LETTER_PATTERN = Pattern.compile(RegexConstants.SYMBOL_PATTERN);

  private static final Logger logger = LoggerFactory.getLogger(TextStatisticsService.class);

  public int countLetters(TextComponent text) {
    return countMatching(text, c -> LETTER_PATTERN.matcher(String.valueOf(c)).matches());
  }

  public int countCharacters(TextComponent text) {
    return countMatching(text, c -> true);
  }

  private int countMatching(
      TextComponent component, Predicate<Character> predicate) {
    int count = 0;
    if (component.getChildren().isEmpty()
        && component.getType() == ComponentType.SYMBOL) {
      char value = component.getSourceText().charAt(0);
      if (predicate.test(value)) {
        count++;
      }
    }
    for (TextComponent child : component.getChildren()) {
      count += countMatching(child, predicate);
    }

    logger.debug("Counted {} letters", count);
    return count;
  }
}
