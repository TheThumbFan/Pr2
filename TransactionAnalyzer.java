package org.example;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class TransactionAnalyzer {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter MONTH_YEAR_FORMATTER = DateTimeFormatter.ofPattern("MM-yyyy");
    private static final int TOP_EXPENSES_LIMIT = 10;

    public static LocalDate parseDate(String dateText) {
        return LocalDate.parse(dateText, DATE_FORMATTER);
    }

    public static double calculateTotalBalance(List<Transaction> transactions) {
        double sum = 0.0;
        for (Transaction tx : transactions) {
            sum += tx.getAmount();
        }
        return sum;
    }

    public static int countTransactionsByMonth(List<Transaction> transactions, String targetMonthYear) {
        int matched = 0;
        for (Transaction tx : transactions) {
            String txMonthYear = parseDate(tx.getDate()).format(MONTH_YEAR_FORMATTER);
            if (txMonthYear.equals(targetMonthYear)) {
                matched++;
            }
        }
        return matched;
    }

    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return transactions.stream()
                .filter(tx -> tx.getAmount() < 0)
                .sorted(Comparator.comparing(Transaction::getAmount))
                .limit(TOP_EXPENSES_LIMIT)
                .collect(Collectors.toList());
    }

    public static List<Transaction> findExpensesInPeriod(List<Transaction> transactions,
                                                         LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(tx -> tx.getAmount() < 0)
                .filter(tx -> {
                    LocalDate txDate = parseDate(tx.getDate());
                    return !txDate.isBefore(startDate) && !txDate.isAfter(endDate);
                })
                .collect(Collectors.toList());
    }

    public static Optional<Transaction> findLargestExpenseInPeriod(List<Transaction> transactions,
                                                                   LocalDate startDate, LocalDate endDate) {
        return findExpensesInPeriod(transactions, startDate, endDate).stream()
                .min(Comparator.comparing(Transaction::getAmount));
    }

    public static Optional<Transaction> findSmallestExpenseInPeriod(List<Transaction> transactions,
                                                                    LocalDate startDate, LocalDate endDate) {
        return findExpensesInPeriod(transactions, startDate, endDate).stream()
                .max(Comparator.comparing(Transaction::getAmount));
    }

    public static Map<String, Double> calculateExpensesByCategory(List<Transaction> transactions) {
        Map<String, Double> totalsByCategory = transactions.stream()
                .filter(tx -> tx.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        Transaction::getDescription,
                        Collectors.summingDouble(tx -> -tx.getAmount())
                ));

        return totalsByCategory.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    public static Map<YearMonth, Double> calculateExpensesByMonth(List<Transaction> transactions) {
        return transactions.stream()
                .filter(tx -> tx.getAmount() < 0)
                .collect(Collectors.groupingBy(
                        tx -> YearMonth.from(parseDate(tx.getDate())),
                        TreeMap::new,
                        Collectors.summingDouble(tx -> -tx.getAmount())
                ));
    }
}
