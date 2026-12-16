package org.example;

import java.io.IOException;
import java.util.List;

@FunctionalInterface
public interface DataSource {
    List<String> readLines() throws IOException;
}
