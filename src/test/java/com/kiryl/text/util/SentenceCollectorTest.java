package com.kiryl.text.util;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.parser.ParserChainFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SentenceCollectorTest {

    private Parser chain;

    @BeforeEach
    void setUp() {
        chain = ParserChainFactory.getChain();
    }

    static Stream<Arguments> textCases() {
        return Stream.of(
                Arguments.of("First sentence. Second sentence.\nThird sentence in new paragraph.", 3),
                Arguments.of("Only one sentence here.", 1),
                Arguments.of("A. B. C. D.", 4)
        );
    }

    @ParameterizedTest(name = "[{index}] ожидается {1} предложени(й)")
    @MethodSource("textCases")
    @DisplayName("Собирает все предложения из всех абзацев текста")
    void shouldCollectSentencesFromAllParagraphs(String input, int expectedCount) throws TextProccesingException {
        TextComponent text = chain.parse(input, "");

        List<TextComponent> sentences = SentenceCollector.collectSentences(text);

        assertEquals(expectedCount, sentences.size());
    }

    @Test
    @DisplayName("Сохраняет порядок предложений: сквозной, по всем абзацам")
    void shouldPreserveOverallOrder() throws TextProccesingException {
        TextComponent text = chain.parse("First.\nSecond.\nThird.", "");

        List<TextComponent> sentences = SentenceCollector.collectSentences(text);

        assertEquals("First.", sentences.get(0).getSourceText());
        assertEquals("Second.", sentences.get(1).getSourceText());
        assertEquals("Third.", sentences.get(2).getSourceText());
    }

    @Test
    @DisplayName("Возвращает изменяемый список, независимый от структуры дерева")
    void shouldReturnMutableListSeparateFromTree() throws TextProccesingException {
        TextComponent text = chain.parse("A. B.", "");

        List<TextComponent> sentences = SentenceCollector.collectSentences(text);
        assertDoesNotThrow(sentences::clear);

        List<TextComponent> sentencesAgain = SentenceCollector.collectSentences(text);
        assertEquals(2, sentencesAgain.size());
    }

    @Test
    @DisplayName("Каждый вызов возвращает новый объект списка")
    void shouldReturnNewListInstanceOnEachCall() throws TextProccesingException {
        TextComponent text = chain.parse("A. B.", "");

        List<TextComponent> first = SentenceCollector.collectSentences(text);
        List<TextComponent> second = SentenceCollector.collectSentences(text);

        assertNotSame(first, second);
        assertEquals(first, second); // содержимое одинаковое
    }
}