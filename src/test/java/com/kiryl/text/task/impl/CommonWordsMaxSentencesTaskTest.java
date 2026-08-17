package com.kiryl.text.task.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.parser.ParserChainFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommonWordsMaxSentencesTaskTest {

  private Parser chain;
  private CommonWordsMaxSentencesTask task;

  @BeforeEach
  void setUp() {
    chain = ParserChainFactory.getChain();
    task = new CommonWordsMaxSentencesTask();
  }

  @Nested
  @DisplayName("Базовые случаи")
  class BasicCases {

    @Test
    @DisplayName("Возвращает 0, если во всех предложениях разные слова")
    void shouldReturnZeroWhenNoCommonWords() throws TextProccesingException {
      TextComponent text = chain.parse("Cats sleep. Dogs run.", "");
      int result = task.execute(text);
      assertEquals(0, result);
    }

    @Test
    @DisplayName("Возвращает 0 для единственного предложения (не с кем пересекаться)")
    void shouldReturnZeroForSingleSentence() throws TextProccesingException {
      TextComponent text = chain.parse("Cats sleep well.", "");
      int result = task.execute(text);
      assertEquals(0, result);
    }

    @Test
    @DisplayName("Находит слово, общее для двух предложений")
    void shouldFindWordCommonToTwoSentences() throws TextProccesingException {
      TextComponent text = chain.parse("Cats sleep well. Dogs sleep too.", "");

      int result = task.execute(text);

      assertEquals(2, result);
    }
  }

  @Nested
  @DisplayName("Учёт пунктуации при сравнении слов")
  class PunctuationSensitivity {

    @Test
    @DisplayName("Слово с запятой и без не считаются одинаковыми")
    void shouldTreatWordWithAndWithoutPunctuationAsDifferent() throws TextProccesingException {
      TextComponent text = chain.parse("I see a cat, run. I see a cat run.", "");

      int result = task.execute(text);
      assertEquals(2, result);
    }
  }

  @ParameterizedTest(name = "[{index}] \"{0}\" -> максимум {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "One sentence only. | 0",
        "Alpha beta. Alpha gamma. Alpha delta. | 3",
        "No overlap here. Totally different words. | 0"
      })
  @DisplayName("Проверка максимума на разных наборах предложений")
  void shouldCalculateMaxCorrectly(String input, int expectedMax) throws TextProccesingException {
    TextComponent text = chain.parse(input, "");

    int result = task.execute(text);

    assertEquals(expectedMax, result);
  }
}
