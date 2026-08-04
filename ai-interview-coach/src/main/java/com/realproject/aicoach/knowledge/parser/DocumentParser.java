package com.realproject.aicoach.knowledge.parser;

import java.io.IOException;
import java.nio.file.Path;

public interface DocumentParser {

    boolean supports(String extension);

    String parse(Path path) throws IOException;
}
