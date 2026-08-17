package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.entity.impl.LeafComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.AbstractParser;

public class SymbolParser extends AbstractParser {

  public SymbolParser() {
    super(null);
  }

  @Override
  public TextComponent parse(String rawSymbol, String separator) throws TextProccesingException {
    return new LeafComponent(rawSymbol.charAt(0), separator);
  }
}
