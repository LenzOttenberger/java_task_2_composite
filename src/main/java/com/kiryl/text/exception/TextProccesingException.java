package com.kiryl.text.exception;

public class TextProccesingException extends Exception {
  public TextProccesingException(String message) {
    super(message);
  }

  public TextProccesingException(String message, Throwable cause) {
    super(message, cause);
  }
}
