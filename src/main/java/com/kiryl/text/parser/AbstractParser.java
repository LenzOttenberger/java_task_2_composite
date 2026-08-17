package com.kiryl.text.parser;

public abstract class AbstractParser implements Parser {
  protected final Parser nextParser;

  protected AbstractParser(Parser nextParser) {
    this.nextParser = nextParser;
  }
}
