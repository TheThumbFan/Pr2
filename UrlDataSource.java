package org.example;

import lombok.RequiredArgsConstructor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RequiredArgsConstructor
public class UrlDataSource implements DataSource {
    private final String endpointUrl;

    @Override
    public List<String> readLines() throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(URI.create(endpointUrl).toURL().openStream(), StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        }
    }
}
