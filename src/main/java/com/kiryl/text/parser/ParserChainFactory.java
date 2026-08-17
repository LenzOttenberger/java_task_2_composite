package com.kiryl.text.parser;

import com.kiryl.text.parser.impl.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ParserChainFactory {
  private static Parser chainInstance;

  private ParserChainFactory() {}

  private static final Logger logger = LoggerFactory.getLogger(ParserChainFactory.class);

  public static Parser getChain() {
    if (chainInstance == null) {
      logger.info("Creating parsers chain");
      chainInstance = buildChain();
    }

    return chainInstance;
  }

  private static Parser buildChain() {
    Parser symbolParser = new SymbolParser();
    Parser lexemeParser = new LexemeParser(symbolParser);
    Parser sentenceParser = new SentenceParser(lexemeParser);
    Parser paragraphParser = new ParagraphParser(sentenceParser);
    return new TextParser(paragraphParser);
  }
}
