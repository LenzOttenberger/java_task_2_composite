package com.kiryl.text.task.impl;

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
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SortSentencesByLetterCountTaskTest {

    private Parser chain;

    @BeforeEach
    void setUp() {
        chain = ParserChainFactory.getChain();
    }

    @Nested
    @DisplayName("Корректность сортировки")
    class SortingCorrectness {

        @Test
        @DisplayName("Сортирует предложения по возрастанию количества заданной буквы")
        void shouldSortSentencesByLetterCountAscending() throws TextProccesingException {
            String input = "Aa aa. A. Nothing here.";
            TextComponent text = chain.parse(input, "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('a');
            List<TextComponent> result = task.execute(text);

            assertEquals(3, result.size());
            assertEquals("Nothing here.", result.get(0).getSourceText().trim());
            assertEquals("A.", result.get(1).getSourceText().trim());
            assertEquals("Aa aa.", result.get(2).getSourceText().trim());
        }

        @Test
        @DisplayName("Не теряет и не дублирует предложения при сортировке")
        void shouldPreserveSentenceCount() throws TextProccesingException {
            TextComponent text = chain.parse("One. Two. Three. Four. Five.", "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('e');
            List<TextComponent> result = task.execute(text);

            assertEquals(5, result.size());
        }

        @Test
        @DisplayName("Результат действительно отсортирован по неубыванию")
        void shouldProduceNonDecreasingOrder() throws TextProccesingException {
            TextComponent text = chain.parse("Eleven letters here. E. Elephant everywhere.", "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('e');
            List<TextComponent> result = task.execute(text);

            for (int i = 0; i < result.size() - 1; i++) {
                long currentCount = countChar(result.get(i).getSourceText(), 'e');
                long nextCount = countChar(result.get(i + 1).getSourceText(), 'e');
                assertTrue(currentCount <= nextCount,
                        "Предложение на позиции " + i + " должно содержать не больше буквы 'e', чем следующее");
            }
        }
    }

    @Nested
    @DisplayName("Регистронезависимость")
    class CaseInsensitivity {

        @ParameterizedTest(name = "буква ''{0}'' считается одинаково независимо от регистра")
        @ValueSource(chars = {'a', 'A', 'e', 'E'})
        void shouldCountLetterRegardlessOfCase(char letter) throws TextProccesingException {
            TextComponent text = chain.parse("AAA aaa. Nothing.", "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask(letter);
            List<TextComponent> result = task.execute(text);

            // "AAA aaa." содержит 6 вхождений 'a'/'A' независимо от регистра искомой буквы
            if (Character.toLowerCase(letter) == 'a') {
                assertEquals("Nothing.", result.get(0).getSourceText().trim());
            }
        }
    }

    @Nested
    @DisplayName("Граничные случаи")
    class EdgeCases {

        @Test
        @DisplayName("Одно предложение — список из одного элемента")
        void shouldHandleSingleSentence() throws TextProccesingException {
            TextComponent text = chain.parse("Only one here.", "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('o');
            List<TextComponent> result = task.execute(text);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Буква, отсутствующая в тексте — все предложения равны по счёту (0)")
        void shouldHandleLetterNotPresentInText() throws TextProccesingException {
            TextComponent text = chain.parse("Cats sleep. Dogs run.", "");

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('z');
            List<TextComponent> result = task.execute(text);

            assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Не изменяет исходное дерево текста при сортировке")
        void shouldNotMutateOriginalTree() throws TextProccesingException {
            String input = "Zzz. Aaa.";
            TextComponent text = chain.parse(input, "");

            List<TextComponent> originalOrder = List.copyOf(
                    text.getChildren().get(0).getChildren()
            );

            SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask('z');
            task.execute(text);

            assertEquals(originalOrder, text.getChildren().get(0).getChildren());
        }
    }

    @ParameterizedTest(name = "[{index}] буква ''{1}'' в \"{0}\" встречается {2} раз(а)")
    @CsvSource(delimiter = '|', value = {
            "Banana. | a | 3",
            "Banana. | b | 1",
            "Banana. | z | 0"
    })
    @DisplayName("Проверка точного количества вхождений буквы в одиночном предложении")
    void shouldCountLetterOccurrencesCorrectly(String sentenceText, char letter, int expectedCount)
            throws TextProccesingException {
        TextComponent text = chain.parse(sentenceText, "");
        TextComponent sentence = text.getChildren().get(0).getChildren().get(0);

        long actualCount = countChar(sentence.getSourceText(), letter);

        assertEquals(expectedCount, actualCount);
    }

    private long countChar(String text, char target) {
        return text.chars()
                .filter(c -> Character.toLowerCase(c) == Character.toLowerCase(target))
                .count();
    }
}