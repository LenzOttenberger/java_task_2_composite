package com.kiryl.text.io.impl;

import com.kiryl.text.exception.TextReadException;
import com.kiryl.text.io.FileReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileReaderImpl implements FileReader {
  private static final Logger logger = LoggerFactory.getLogger(FileReaderImpl.class);

  @Override
  public String readFile(Path path) throws TextReadException {
    logger.info("Start reading file: {}", path);
    try {
      return Files.readString(path, StandardCharsets.UTF_8);
    } catch (IOException e) {
      if (path == null) {
        logger.error("Path cannot be null {}", path, e);
        throw new TextReadException("Path cannot be null");
      } else if (!Files.exists(path)) {
        logger.error("File doesn't exist {}", path, e);
        throw new TextReadException("File doesn't exist");
      } else if (!Files.isReadable(path)) {
        logger.error("No right to read file {}", path, e);
        throw new TextReadException("No rights to read file");
      } else {
        logger.error("Can't read file {}", path, e);
        throw new TextReadException("Can't read file");
      }
    }
  }
}
