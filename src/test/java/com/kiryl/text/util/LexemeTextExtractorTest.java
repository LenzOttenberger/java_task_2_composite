package com.kiryl.text.util;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.parser.ParserChainFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LexemeTextExtractorTest {

    private Parser chain;

    @BeforeEach
    void setUp() {
        chain = ParserChainFactory.getChain();
    }

    @ParameterizedTest(name = "[{index}] лексема #{1} в \"{0}\" -> \"{2}\"")
    @CsvSource(delimiter = '|', value = {
            "Hello world. | 0 | Hello",
            "Hello world. | 1 | world.",
            "One two three. | 1 | two"
    })
    @DisplayName("Извлекает чистый текст лексемы по индексу без хвостового separator")
    void shouldExtractRawTextForGivenLexemeIndex(String input, int lexemeIndex, String expected)
            throws TextProccesingException {
        TextComponent text = chain.parse(input, "");
        TextComponent sentence = text.getChildren().get(0).getChildren().get(0);
        TextComponent lexeme = sentence.getChildren().get(lexemeIndex);

        String result = LexemeTextExtractor.getRawText(lexeme);

        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Разница между getRawText и getSourceText — ровно хвостовой separator")
    void shouldDifferFromSourceTextOnlyBySeparator() throws TextProccesingException {
        TextComponent text = chain.parse("Hello world.", "");
        TextComponent sentence = text.getChildren().get(0).getChildren().get(0);
        TextComponent firstLexeme = sentence.getChildren().get(0); // "Hello", separator = " "

        String rawText = LexemeTextExtractor.getRawText(firstLexeme);
        String fullText = firstLexeme.getSourceText();

        assertEquals(fullText, rawText + " ");
    }

    @Test
    @DisplayName("Пустая лексема (пустая строка на входе) даёт пустой результат")
    void shouldReturnEmptyStringForEmptyLexeme() throws TextProccesingException {
        TextComponent text = chain.parse("", "");
        TextComponent sentence = text.getChildren().get(0).getChildren().get(0);
        TextComponent lexeme = sentence.getChildren().get(0);

        String result = LexemeTextExtractor.getRawText(lexeme);

        assertEquals("", result);
    }
}