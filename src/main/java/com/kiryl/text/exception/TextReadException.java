package com.kiryl.text.exception;

public class TextReadException extends TextProccesingException {
    public TextReadException(String message) {
        super(message);
    }

    public TextReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
