package com.kiryl.text.parser;

import com.kiryl.text.entity.TextComponent;
import com.kiryl.text.exception.TextProccesingException;

public interface Parser {
    TextComponent parse(String rawFragment, String separator) throws TextProccesingException;
}
