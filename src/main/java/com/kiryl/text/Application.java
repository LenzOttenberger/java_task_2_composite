package com.kiryl.text;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.io.FileReader;
import com.kiryl.text.io.impl.FileReaderImpl;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.parser.ParserChainFactory;
import com.kiryl.text.service.TextStatisticsService;
import com.kiryl.text.task.impl.CommonWordsMaxSentencesTask;
import com.kiryl.text.task.impl.SortSentencesByLetterCountTask;
import com.kiryl.text.task.impl.SwapFirstLastLexemeTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

// класс написан ИИ, чтобы проверить работоспособность задания

public class Application {

  private static final Logger logger = LoggerFactory.getLogger(Application.class);
  private static final String INPUT_FILE_NAME = "input.txt";
  private static final char LETTER_FOR_TASK_2 = 'e';

  public static void main(String[] args) {
    try {
      Path filePath = resolveInputFilePath();
      logger.info("Запуск приложения с файлом: {}", filePath);

      TextComponent text = parseFile(filePath);

      printRestoredText(text);
      printStatistics(text);
      printTask1Result(text);
      printTask2Result(text);
      printTask3Result(text);

      logger.info("Обработка текста завершена успешно");

    } catch (TextProccesingException | URISyntaxException e) {
      logger.error("Ошибка обработки текста", e);
    }
  }

  private static Path resolveInputFilePath() throws URISyntaxException {
    URL resource = Application.class.getClassLoader().getResource(INPUT_FILE_NAME);
    if (resource == null) {
      throw new IllegalStateException("Файл " + INPUT_FILE_NAME + " не найден в resources");
    }
    return Paths.get(resource.toURI());
  }

  private static TextComponent parseFile(Path filePath) throws TextProccesingException {
    FileReader fileReader = new FileReaderImpl();
    String rawText = fileReader.readFile(filePath);

    Parser chain = ParserChainFactory.getChain();
    return chain.parse(rawText, "");
  }

  private static void printRestoredText(TextComponent text) {
    System.out.println("=== ВОССТАНОВЛЕННЫЙ ТЕКСТ ===");
    System.out.println(text.getSourceText());
    System.out.println();
  }

  private static void printStatistics(TextComponent text) {
    TextStatisticsService statisticsService = new TextStatisticsService();
    int letters = statisticsService.countLetters(text);
    int characters = statisticsService.countCharacters(text);

    System.out.println("=== СТАТИСТИКА ===");
    System.out.println("Букв: " + letters);
    System.out.println("Символов: " + characters);
    System.out.println();
  }

  private static void printTask1Result(TextComponent text) {
    CommonWordsMaxSentencesTask task = new CommonWordsMaxSentencesTask();
    int result = task.execute(text);

    System.out.println("=== ЗАДАЧА 1: Максимум предложений с общими словами ===");
    System.out.println("Результат: " + result);
    System.out.println();
  }

  private static void printTask2Result(TextComponent text) {
    SortSentencesByLetterCountTask task = new SortSentencesByLetterCountTask(LETTER_FOR_TASK_2);
    List<TextComponent> result = task.execute(text);

    System.out.println(
        "=== ЗАДАЧА 2: Предложения по возрастанию буквы '" + LETTER_FOR_TASK_2 + "' ===");
    for (TextComponent sentence : result) {
      System.out.println(sentence.getSourceText().trim());
    }
    System.out.println();
  }

  private static void printTask3Result(TextComponent text) {
    SwapFirstLastLexemeTask task = new SwapFirstLastLexemeTask();
    List<String> result = task.execute(text);

    System.out.println("=== ЗАДАЧА 3: Перестановка первой и последней лексемы ===");
    for (String sentence : result) {
      System.out.println(sentence);
    }
    System.out.println();
  }
}
