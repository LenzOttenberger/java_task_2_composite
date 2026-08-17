package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SentenceParserTest {

    private SentenceParser sentenceParser;

    @BeforeEach
    void setUp() {
        SymbolParser symbolParser = new SymbolParser();
        LexemeParser lexemeParser = new LexemeParser(symbolParser);
        sentenceParser = new SentenceParser(lexemeParser);
    }

    @Nested
    @DisplayName("Деление на лексемы")
    class LexemeSplitting {

        @ParameterizedTest(name = "[{index}] \"{0}\" -> {1} лексем(ы)")
        @CsvSource(delimiter = '|', value = {
                "Hello. | 1",
                "Hello world. | 2",
                "One two three four. | 4"
        })
        void shouldSplitIntoExpectedLexemeCount(String input, int expectedCount) throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse(input, "");

            assertEquals(expectedCount, sentence.getChildren().size());
        }

        @Test
        @DisplayName("Создаёт узел типа SENTENCE")
        void shouldCreateSentenceTypeNode() throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse("Hello world.", "");

            assertEquals(ComponentType.SENTENCE, sentence.getType());
        }

        @Test
        @DisplayName("Каждый ребёнок создаётся как узел типа LEXEME")
        void shouldCreateChildrenWithLexemeType() throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse("Hello world.", "");

            for (TextComponent lexeme : sentence.getChildren()) {
                assertEquals(ComponentType.LEXEME, lexeme.getType());
            }
        }
    }

    @Nested
    @DisplayName("Нормализация пробелов и табов")
    class WhitespaceNormalization {

        @Test
        @DisplayName("Несколько пробелов между словами схлопываются в один")
        void shouldCollapseMultipleSpacesIntoOne() throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse("Hello    world.", "");

            assertEquals("Hello world.", sentence.getSourceText());
        }

        @Test
        @DisplayName("Таб между словами заменяется пробелом")
        void shouldReplaceTabWithSpace() throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse("Hello\tworld.", "");

            assertEquals("Hello world.", sentence.getSourceText());
        }

        @Test
        @DisplayName("Смешанные пробелы и табы схлопываются в один пробел")
        void shouldCollapseMixedWhitespace() throws TextProccesingException {
            TextComponent sentence = sentenceParser.parse("Hello \t \tworld.", "");

            assertEquals("Hello world.", sentence.getSourceText());
        }
    }

    @Test
    @DisplayName("Предложение из одного слова не имеет внутренних разделителей")
    void shouldHandleSingleWordSentence() throws TextProccesingException {
        TextComponent sentence = sentenceParser.parse("Bye.", "");

        assertEquals(1, sentence.getChildren().size());
        assertEquals("Bye.", sentence.getSourceText());
    }
}