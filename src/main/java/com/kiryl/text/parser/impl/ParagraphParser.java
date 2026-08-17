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

public class ParagraphParser extends AbstractParser {
  private static final Pattern SENTENCE_DELIMITER = Pattern.compile(RegexConstants.SENTENCE_DELIMITER);
  private static final String NORMALIZED_SEPARATOR = " ";

  public ParagraphParser(Parser nextParser) {
    super(nextParser);
  }

  private static final Logger logger = LoggerFactory.getLogger(ParagraphParser.class);

  @Override
  public TextComponent parse(String rawParagraph, String separator) throws TextProccesingException {
    CompositeComponent paragraphComponent =
        new CompositeComponent(ComponentType.PARAGRAPH, separator);

    Matcher matcher = SENTENCE_DELIMITER.matcher(rawParagraph);
    int lastEnd = 0;

    while (matcher.find()) {
      String rawSentence = rawParagraph.substring(lastEnd, matcher.start());
      paragraphComponent.addChild(nextParser.parse(rawSentence, NORMALIZED_SEPARATOR));
      lastEnd = matcher.end();
    }

    String lastSentence = rawParagraph.substring(lastEnd);
    paragraphComponent.addChild(nextParser.parse(lastSentence, ""));

    logger.debug("Paragraph was split into {} sentences", paragraphComponent.getChildren().size());
    return paragraphComponent;
  }
}
