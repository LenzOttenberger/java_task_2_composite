package com.kiryl.text.parser;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoundTripTest {

    @Test
    void shouldRestoreSimpleSentence() throws TextProccesingException {
        String original = "Hello world.";

        Parser chain = ParserChainFactory.getChain();
        TextComponent text = chain.parse(original, "");

        assertEquals(original, text.getSourceText());
    }

    @Test
    void shouldRestoreMultipleSentences() throws TextProccesingException {
        String original = "Hello world. Bye now.";

        Parser chain = ParserChainFactory.getChain();
        TextComponent text = chain.parse(original, "");

        assertEquals(original, text.getSourceText());
    }

    @Test
    void shouldRestoreMultipleParagraphs() throws TextProccesingException {
        String original = "First paragraph here.\nSecond paragraph here.";

        Parser chain = ParserChainFactory.getChain();
        TextComponent text = chain.parse(original, "");

        assertEquals(original, text.getSourceText());
    }

    @Test
    void shouldNormalizeMultipleSpacesIntoOne() throws TextProccesingException {
        String original = "Hello    world.";       // 4 пробела
        String expected = "Hello world.";           // нормализовано в 1

        Parser chain = ParserChainFactory.getChain();
        TextComponent text = chain.parse(original, "");

        assertEquals(expected, text.getSourceText());
    }

    @Test
    void shouldNormalizeTabsIntoSpace() throws TextProccesingException {
        String original = "Hello\tworld.";
        String expected = "Hello world.";

        Parser chain = ParserChainFactory.getChain();
        TextComponent text = chain.parse(original, "");

        assertEquals(expected, text.getSourceText());
    }
}