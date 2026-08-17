package com.kiryl.text.parser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ParserChainFactoryTest {

  @Test
  @DisplayName("Возвращает не null цепочку парсеров")
  void shouldReturnNonNullChain() {
    Parser chain = ParserChainFactory.getChain();

    assertNotNull(chain);
  }

  @Test
  @DisplayName("Возвращает один и тот же экземпляр при повторных вызовах (синглтон)")
  void shouldReturnSameInstanceOnRepeatedCalls() {
    Parser first = ParserChainFactory.getChain();
    Parser second = ParserChainFactory.getChain();

    assertSame(first, second);
  }
}
