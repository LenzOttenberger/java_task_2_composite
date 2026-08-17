package com.kiryl.text.task.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.parser.ParserChainFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwapFirstLastLexemeTaskTest {

    private Parser chain;
    private SwapFirstLastLexemeTask task;

    @BeforeEach
    void setUp() {
        chain = ParserChainFactory.getChain();
        task = new SwapFirstLastLexemeTask();
    }

    @Test
    @DisplayName("Меняет местами первую и последнюю лексему")
    void shouldSwapFirstAndLastLexeme() throws TextProccesingException {
        TextComponent text = chain.parse("It is a layout.", "");

        List<String> result = task.execute(text);

        assertEquals("layout. is a It", result.get(0));
    }

    @Test
    @DisplayName("Не меняет предложение из одного слова")
    void shouldNotChangeSingleWordSentence() throws TextProccesingException {
        TextComponent text = chain.parse("Bye.", "");

        List<String> result = task.execute(text);

        assertEquals("Bye.", result.get(0));
    }

    @Test
    @DisplayName("Корректно меняет местами лексемы в предложении из двух слов")
    void shouldSwapInTwoWordSentence() throws TextProccesingException {
        TextComponent text = chain.parse("Hello world.", "");

        List<String> result = task.execute(text);

        assertEquals("world. Hello", result.get(0));
    }

    @ParameterizedTest(name = "предложение \"{0}\" сохраняет длину после перестановки")
    @ValueSource(strings = {
            "It is a long established fact that a reader will be distracted.",
            "A simple test sentence here now.",
            "Short one.",
            "Only.",
            "Two words."
    })
    @DisplayName("Длина предложения не меняется после перестановки лексем")
    void shouldPreserveSentenceLength(String sentence) throws TextProccesingException {
        TextComponent text = chain.parse(sentence, "");

        List<String> result = task.execute(text);

        assertEquals(sentence.length(), result.get(0).length());
    }

    @Test
    @DisplayName("Обрабатывает несколько предложений независимо друг от друга")
    void shouldHandleMultipleSentencesIndependently() throws TextProccesingException {
        TextComponent text = chain.parse("First one. Second sentence.", "");

        List<String> result = task.execute(text);

        assertEquals(2, result.size());
        assertEquals("one. First", result.get(0));
        assertEquals("sentence. Second", result.get(1));
    }

    @Test
    @DisplayName("Не меняет длину всего текста в совокупности")
    void shouldPreserveTotalTextLength() throws TextProccesingException {
        String original = "It is a layout. Hello world today.";
        TextComponent text = chain.parse(original, "");

        List<String> result = task.execute(text);

        int totalResultLength = result.stream().mapToInt(String::length).sum();
        int totalOriginalLength = text.getSourceText().length();

        assertTrue(totalResultLength <= totalOriginalLength + result.size());
        // допуск на разделители между предложениями, если считаем raw-конкатенацию
    }
}