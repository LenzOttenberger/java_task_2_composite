package com.kiryl.text.task;

import com.kiryl.text.entity.TextComponent;

public interface TextTask<R> {
    R execute(TextComponent text);
}