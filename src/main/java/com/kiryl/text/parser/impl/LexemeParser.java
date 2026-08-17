package com.kiryl.text.parser.impl;

import com.kiryl.text.entity.ComponentType;
import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.entity.impl.CompositeComponent;
import com.kiryl.text.exception.TextProccesingException;
import com.kiryl.text.parser.AbstractParser;
import com.kiryl.text.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LexemeParser extends AbstractParser {

    public LexemeParser(Parser nextParser) {
        super(nextParser);
    }

    private static final Logger logger = LoggerFactory.getLogger(LexemeParser.class);

    @Override
    public TextComponent parse(String rawLexeme, String separator) throws TextProccesingException {
        CompositeComponent lexemeComponent =
                new CompositeComponent(ComponentType.LEXEME, separator);

        for (char c : rawLexeme.toCharArray()) {
            lexemeComponent.addChild(nextParser.parse(String.valueOf(c), ""));
        }

        logger.debug("Lexeme was split into {} symbols", lexemeComponent.getChildren().size());
        return lexemeComponent;
    }
}