package org.example;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionCSVReader {

    private static final String DELIMITER = ",";
    private static final String UTF8_BOM = "\uFEFF";

    public static List<Transaction> readTransactions(String sourceLocation) {
        DataSource dataSource = isHttpUrl(sourceLocation)
                ? new UrlDataSource(sourceLocation)
                : new FileDataSource(Path.of(sourceLocation));
        return readTransactions(dataSource);
    }

    private static boolean isHttpUrl(String value) {
        return value.startsWith("http://") || value.startsWith("https://");
    }

    public static List<Transaction> readTransactions(DataSource dataSource) {
        try {
            return parseTransactions(dataSource.readLines());
        } catch (IOException ex) {
            System.err.println("Помилка читання даних: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<Transaction> parseTransactions(List<String> lines) {
        List<Transaction> parsed = new ArrayList<>();
        for (String line : lines) {
            Transaction item = parseLine(line);
            if (item != null) {
                parsed.add(item);
            }
        }
        return parsed;
    }

    public static Transaction parseLine(String rawLine) {
        if (rawLine == null) {
            return null;
        }
        String cleaned = rawLine.replace(UTF8_BOM, "").trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        String[] parts = cleaned.split(DELIMITER, 3);
        if (parts.length < 3) {
            return null;
        }
        try {
            double amount = Double.parseDouble(parts[1].trim());
            return new Transaction(parts[0].trim(), amount, parts[2].trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
