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

public class TextParser extends AbstractParser {
  private static final Pattern PARAGRAPH_DELIMITER =
      Pattern.compile(RegexConstants.PARAGRAPH_DELIMITER);
  private static final String NORMALIZED_DELIMITER = "\n";

  public TextParser(Parser nextParser) {
    super(nextParser);
  }

  private static final Logger logger = LoggerFactory.getLogger(TextParser.class);

  @Override
  public TextComponent parse(String rawText, String separator) throws TextProccesingException {
    CompositeComponent textComponent = new CompositeComponent(ComponentType.TEXT, separator);

    Matcher matcher = PARAGRAPH_DELIMITER.matcher(rawText);
    int lastEnd = 0;

    while (matcher.find()) {
      String rawParagraph = rawText.substring(lastEnd, matcher.start());
      textComponent.addChild(nextParser.parse(rawParagraph, NORMALIZED_DELIMITER));
      lastEnd = matcher.end();
    }

    String lastParagraph = rawText.substring(lastEnd);
    textComponent.addChild(nextParser.parse(lastParagraph, ""));

    logger.debug("Text was split into {} paragraphs", textComponent.getChildren().size());
    return textComponent;
  }
}
