package com.kiryl.text.service;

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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TextStatisticsServiceTest {

    private TextStatisticsService statisticsService;
    private Parser chain;

    @BeforeEach
    void setUp() {
        statisticsService = new TextStatisticsService();
        chain = ParserChainFactory.getChain();
    }

    @Nested
    @DisplayName("Подсчёт символов")
    class CharacterCounting {

        @Test
        @DisplayName("Считает все символы, включая пробелы и пунктуацию")
        void shouldCountAllCharactersIncludingSpacesAndPunctuation() throws TextProccesingException {
            TextComponent text = chain.parse("Hi!", "");

            int result = statisticsService.countCharacters(text);

            assertEquals(3, result); // 'H', 'i', '!'
        }

        @Test
        @DisplayName("Считает не-пробельные символы (пробелы между лексемами не хранятся как узлы)")
        void shouldCountOnlyNonSpaceCharacters() throws TextProccesingException {
            TextComponent text = chain.parse("Hi Bob.", "");
            int result = statisticsService.countCharacters(text);
            assertEquals(6, result); // 'H','i','B','o','b','.' — без пробела
        }
    }

    @Nested
    @DisplayName("Подсчёт букв")
    class LetterCounting {

        @ParameterizedTest(name = "текст \"{0}\" содержит {1} букв")
        @CsvSource({
                "Hi!, 2",
                "Hello world., 10",
                "'', 0",
                "123!, 0",
                "по английски, 11"
        })
        @DisplayName("Считает только буквы, исключая пунктуацию/цифры/пробелы")
        void shouldCountOnlyLetters(String input, int expectedLetters) throws TextProccesingException {
            TextComponent text = chain.parse(input, "");

            int result = statisticsService.countLetters(text);

            assertEquals(expectedLetters, result);
        }
    }

    @Test
    @DisplayName("Количество букв не превышает количество символов")
    void lettersCountShouldNeverExceedCharactersCount() throws TextProccesingException {
        TextComponent text = chain.parse("It has survived not only five centuries, but also!", "");

        int letters = statisticsService.countLetters(text);
        int characters = statisticsService.countCharacters(text);

        assertAll(
                () -> assertEquals(true, letters <= characters),
                () -> assertEquals(true, letters > 0),
                () -> assertEquals(true, characters > 0)
        );
    }
}