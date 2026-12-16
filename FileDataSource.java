package org.example;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RequiredArgsConstructor
public class FileDataSource implements DataSource {
    private final Path filePath;

    @Override
    public List<String> readLines() throws IOException {
        return Files.readAllLines(filePath, StandardCharsets.UTF_8);
    }
}
