package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LexemeParserTest {

  private LexemeParser lexemeParser;

  @BeforeEach
  void setUp() {
    SymbolParser symbolParser = new SymbolParser();
    lexemeParser = new LexemeParser(symbolParser);
  }

  @ParameterizedTest(name = "[{index}] \"{0}\" -> {1} символ(ов)")
  @CsvSource({"cat, 3", "cat., 4", "a, 1", "'', 0"})
  @DisplayName("Разбивает лексему на ожидаемое число символов")
  void shouldSplitIntoExpectedSymbolCount(String input, int expectedSymbols)
      throws TextProccesingException {
    TextComponent lexeme = lexemeParser.parse(input, "");

    assertEquals(expectedSymbols, lexeme.getChildren().size());
  }

  @Test
  @DisplayName("Создаёт узел типа LEXEME")
  void shouldCreateLexemeTypeNode() throws TextProccesingException {
    TextComponent lexeme = lexemeParser.parse("cat", "");

    assertEquals(ComponentType.LEXEME, lexeme.getType());
  }

  @Test
  @DisplayName("Каждый символ создаётся как отдельный узел типа SYMBOL")
  void shouldCreateEachChildAsSymbolType() throws TextProccesingException {
    TextComponent lexeme = lexemeParser.parse("hi", "");

    for (TextComponent symbol : lexeme.getChildren()) {
      assertEquals(ComponentType.SYMBOL, symbol.getType());
    }
  }

  @Test
  @DisplayName("Между символами нет разделителя — они идут подряд")
  void shouldHaveNoSeparatorBetweenSymbols() throws TextProccesingException {
    TextComponent lexeme = lexemeParser.parse("cat", "");

    assertEquals("cat", lexeme.getSourceText());
  }

  @Test
  @DisplayName("Передаёт собственный separator узлу лексемы")
  void shouldPassOwnSeparatorToLexemeNode() throws TextProccesingException {
    TextComponent lexeme = lexemeParser.parse("cat", " ");

    assertEquals("cat ", lexeme.getSourceText());
  }
}
