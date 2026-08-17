package com.kiryl.text.io;

import com.kiryl.text.exception.TextReadException;

import java.nio.file.Path;

public interface FileReader {
  String readFile(Path path) throws TextReadException;
}
