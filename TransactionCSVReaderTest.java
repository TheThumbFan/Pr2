package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;

class TransactionCSVReaderTest {

    @Test
    public void testParseLine() {
        Transaction tx = TransactionCSVReader.parseLine("05-12-2023,-450,Сільпо");

        Assertions.assertNotNull(tx);
        Assertions.assertEquals("05-12-2023", tx.getDate());
        Assertions.assertEquals(-450.0, tx.getAmount());
        Assertions.assertEquals("Сільпо", tx.getDescription());
    }

    @Test
    public void testParseLineSkipsHeaderAndInvalidLines() {
        Assertions.assertNull(TransactionCSVReader.parseLine("Дата,Сума,Категорія"));
        Assertions.assertNull(TransactionCSVReader.parseLine(""));
        Assertions.assertNull(TransactionCSVReader.parseLine("05-12-2023,-450"));
    }

    @Test
    public void testParseTransactionsFromLines() {
        List<String> lines = List.of(
                "Дата,Сума,Категорія",
                "05-12-2023,-450,Сільпо",
                "",
                "10-12-2023,8000,Зарплата");

        List<Transaction> parsed = TransactionCSVReader.parseTransactions(lines);

        Assertions.assertEquals(List.of(
                new Transaction("05-12-2023", -450.0, "Сільпо"),
                new Transaction("10-12-2023", 8000.0, "Зарплата")), parsed);
    }

    @Test
    public void testReadTransactionsFromCsvFile() throws URISyntaxException {
        Path csvPath = Path.of(getClass().getResource("/test-transactions.csv").toURI());

        List<Transaction> loaded = TransactionCSVReader.readTransactions(csvPath.toString());

        Assertions.assertEquals(14, loaded.size(), "Заголовок має бути пропущений, усі 14 записів зчитані");
        Assertions.assertEquals(new Transaction("05-12-2023", -450.0, "Сільпо"), loaded.get(0));
        Assertions.assertEquals(new Transaction("05-01-2024", -500.0, "Сільпо"), loaded.get(loaded.size() - 1));
    }

    @Test
    public void testReadTransactionsFromCustomDataSource() {
        DataSource customSource = () -> List.of("01-01-2024,-100,Кафе", "02-01-2024,200,Подарунок");

        List<Transaction> loaded = TransactionCSVReader.readTransactions(customSource);

        Assertions.assertEquals(2, loaded.size());
        Assertions.assertEquals("Кафе", loaded.get(0).getDescription());
    }

    @Test
    public void testReadTransactionsFromMissingFileReturnsEmptyList() {
        List<Transaction> loaded = TransactionCSVReader.readTransactions("missing-test-transactions.csv");

        Assertions.assertTrue(loaded.isEmpty());
    }
}
