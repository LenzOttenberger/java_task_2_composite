package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SymbolParserTest {

  private final SymbolParser symbolParser = new SymbolParser();

  @ParameterizedTest(name = "символ ''{0}'' парсится корректно")
  @ValueSource(strings = {"a", "Z", "5", ".", ",", " ", "я"})
  @DisplayName("Создаёт лист с типом SYMBOL для любого одиночного символа")
  void shouldParseAnySingleCharacter(String input) throws TextProccesingException {
    TextComponent symbol = symbolParser.parse(input, "");

    assertEquals(ComponentType.SYMBOL, symbol.getType());
    assertEquals(input, symbol.getSourceText());
  }

  @Test
  @DisplayName("Не имеет детей — терминальный узел дерева")
  void shouldHaveNoChildren() throws TextProccesingException {
    TextComponent symbol = symbolParser.parse("a", "");

    assertTrue(symbol.getChildren().isEmpty());
  }

  @Test
  @DisplayName("Учитывает переданный separator при восстановлении")
  void shouldIncludeSeparatorInSourceText() throws TextProccesingException {
    TextComponent symbol = symbolParser.parse("a", "!");

    assertEquals("a!", symbol.getSourceText());
  }
}
