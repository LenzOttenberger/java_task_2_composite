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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParagraphParserTest {

    private ParagraphParser paragraphParser;

    @BeforeEach
    void setUp() {
        SymbolParser symbolParser = new SymbolParser();
        LexemeParser lexemeParser = new LexemeParser(symbolParser);
        SentenceParser sentenceParser = new SentenceParser(lexemeParser);
        paragraphParser = new ParagraphParser(sentenceParser);
    }

    @Nested
    @DisplayName("Деление на предложения")
    class SentenceSplitting {

        @ParameterizedTest(name = "[{index}] \"{0}\" -> {1} предложени(й)")
        @CsvSource(delimiter = '|', value = {
                "Just one sentence here. | 1",
                "First one. Second one. | 2",
                "One! Two? Three. | 3"
        })
        void shouldSplitIntoExpectedSentenceCount(String input, int expectedCount) throws TextProccesingException {
            TextComponent paragraph = paragraphParser.parse(input, "");

            assertEquals(expectedCount, paragraph.getChildren().size());
        }

        @Test
        @DisplayName("Создаёт узел типа PARAGRAPH")
        void shouldCreateParagraphTypeNode() throws TextProccesingException {
            TextComponent paragraph = paragraphParser.parse("Hello world.", "");

            assertEquals(ComponentType.PARAGRAPH, paragraph.getType());
        }

        @Test
        @DisplayName("Каждый ребёнок создаётся как узел типа SENTENCE")
        void shouldCreateChildrenWithSentenceType() throws TextProccesingException {
            TextComponent paragraph = paragraphParser.parse("First. Second.", "");

            for (TextComponent sentence : paragraph.getChildren()) {
                assertEquals(ComponentType.SENTENCE, sentence.getType());
            }
        }
    }

    @Nested
    @DisplayName("Распознавание разных знаков конца предложения")
    class SentenceEndMarkers {

        static Stream<Arguments> endMarkerCases() {
            return Stream.of(
                    Arguments.of("Really?", 1),
                    Arguments.of("Really! Yes.", 2),
                    Arguments.of("What... Is that so?", 2)
            );
        }

        @ParameterizedTest(name = "[{index}] {1} предложени(й) в зависимости от знака конца")
        @MethodSource("endMarkerCases")
        void shouldSplitOnDifferentEndMarkers(String input, int expectedCount) throws TextProccesingException {
            TextComponent paragraph = paragraphParser.parse(input, "");

            assertEquals(expectedCount, paragraph.getChildren().size());
        }
    }

    @Test
    @DisplayName("Нормализует разделитель между предложениями в один пробел")
    void shouldNormalizeMultipleSpacesBetweenSentences() throws TextProccesingException {
        String input = "First.   Second.";
        String expected = "First. Second.";

        TextComponent paragraph = paragraphParser.parse(input, "");

        assertEquals(expected, paragraph.getSourceText());
    }

    @Test
    @DisplayName("Последнее предложение не имеет хвостового разделителя")
    void shouldNotAddSeparatorAfterLastSentence() throws TextProccesingException {
        TextComponent paragraph = paragraphParser.parse("Only sentence.", "");

        assertEquals("Only sentence.", paragraph.getSourceText());
    }
}