package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.entity.impl.CompositeComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.AbstractParser;
import com.kiryl.text.parser.Parser;
import com.kiryl.text.util.RegexConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SentenceParser extends AbstractParser {
  private static final Pattern LEXEME_DELIMITER = Pattern.compile(RegexConstants.LEXEME_DELIMITER);
  private static final String NORMALIZED_SEPARATOR = " ";

  public SentenceParser(Parser nextParser) {
    super(nextParser);
  }

  private static final Logger logger = LoggerFactory.getLogger(SentenceParser.class);

  @Override
  public TextComponent parse(String rawSentence, String separator) throws TextProccesingException {
    CompositeComponent sentenceComponent =
        new CompositeComponent(ComponentType.SENTENCE, separator);

    Matcher matcher = LEXEME_DELIMITER.matcher(rawSentence);
    int lastEnd = 0;

    while (matcher.find()) {
      String rawLexeme = rawSentence.substring(lastEnd, matcher.start());
      sentenceComponent.addChild(nextParser.parse(rawLexeme, NORMALIZED_SEPARATOR));
      lastEnd = matcher.end();
    }

    String lastLexeme = rawSentence.substring(lastEnd);
    sentenceComponent.addChild(nextParser.parse(lastLexeme, ""));

    logger.debug("Sentence was split into {} lexemes", sentenceComponent.getChildren().size());
    return sentenceComponent;
  }
}
