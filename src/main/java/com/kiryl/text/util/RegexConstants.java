package com.kiryl.text.util;

public class RegexConstants {
  private RegexConstants() {};

  public static final String PARAGRAPH_DELIMITER = "\\r?\\n";
  public static final String SENTENCE_DELIMITER = "(?<=[.!?])\\s+";
  public static final String LEXEME_DELIMITER = "\\s+";
  public static final String SYMBOL_PATTERN = "\\p{L}";
}
