package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextParserTest {

  private TextParser textParser;

  @BeforeEach
  void setUp() {
    SymbolParser symbolParser = new SymbolParser();
    LexemeParser lexemeParser = new LexemeParser(symbolParser);
    SentenceParser sentenceParser = new SentenceParser(lexemeParser);
    ParagraphParser paragraphParser = new ParagraphParser(sentenceParser);
    textParser = new TextParser(paragraphParser);
  }

  @Nested
  @DisplayName("Деление на абзацы")
  class ParagraphSplitting {

    static Stream<Arguments> paragraphCases() {
      return Stream.of(
          Arguments.of("Just one paragraph here.", 1),
          Arguments.of("First paragraph.\nSecond paragraph.", 2),
          Arguments.of("One.\nTwo.\nThree.", 3));
    }

    @ParameterizedTest(name = "[{index}] {1} абзац(ев) в тексте")
    @MethodSource("paragraphCases")
    void shouldSplitIntoExpectedParagraphCount(String input, int expectedCount)
        throws TextProccesingException {
      TextComponent text = textParser.parse(input, "");

      assertEquals(expectedCount, text.getChildren().size());
    }

    @Test
    @DisplayName("Корневой узел имеет тип TEXT")
    void shouldCreateRootWithTextType() throws TextProccesingException {
      TextComponent text = textParser.parse("Hello.", "");

      assertEquals(ComponentType.TEXT, text.getType());
    }

    @Test
    @DisplayName("Каждый ребёнок корня имеет тип PARAGRAPH")
    void shouldCreateChildrenWithParagraphType() throws TextProccesingException {
      TextComponent text = textParser.parse("First.\nSecond.", "");

      for (TextComponent paragraph : text.getChildren()) {
        assertEquals(ComponentType.PARAGRAPH, paragraph.getType());
      }
    }
  }

  @Nested
  @DisplayName("Обработка разных видов переноса строк")
  class LineSeparatorHandling {

    static Stream<Arguments> lineSeparatorCases() {
      return Stream.of(Arguments.of("First.\nSecond.", 2), Arguments.of("First.\r\nSecond.", 2));
    }

    @ParameterizedTest(name = "разделитель распознаётся как перенос абзаца, ожидается {1}")
    @MethodSource("lineSeparatorCases")
    void shouldRecognizeBothLfAndCrLf(String input, int expectedParagraphs)
        throws TextProccesingException {
      TextComponent text = textParser.parse(input, "");

      assertEquals(expectedParagraphs, text.getChildren().size());
    }

    @Test
    @DisplayName("Разделитель нормализуется в единый \\n при восстановлении")
    void shouldNormalizeCrLfToLf() throws TextProccesingException {
      String input = "First.\r\nSecond.";
      String expected = "First.\nSecond.";

      TextComponent text = textParser.parse(input, "");

      assertEquals(expected, text.getSourceText());
    }
  }

  @Test
  @DisplayName("Пустой текст даёт один пустой абзац")
  void shouldHandleEmptyText() throws TextProccesingException {
    TextComponent text = textParser.parse("", "");

    assertEquals(1, text.getChildren().size());
    assertEquals("", text.getSourceText());
  }
}
