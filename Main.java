package org.example;

import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String sourceUrl = "https://informer.com.ua/dut/java/pr2.csv";

        List<Transaction> transactions = TransactionCSVReader.readTransactions(sourceUrl);
        for (Transaction tx : transactions) {
            System.out.println(tx);
        }
        System.out.println();

        double totalBalance = TransactionAnalyzer.calculateTotalBalance(transactions);
        TransactionReportGenerator.printBalanceReport(totalBalance);

        String targetMonth = "01-2024";
        int countInMonth = TransactionAnalyzer.countTransactionsByMonth(transactions, targetMonth);
        TransactionReportGenerator.printTransactionsCountByMonth(targetMonth, countInMonth);

        List<Transaction> topExpenses = TransactionAnalyzer.findTopExpenses(transactions);
        TransactionReportGenerator.printTopExpensesReport(topExpenses);
        System.out.println();

        LocalDate periodStart = LocalDate.of(2023, 12, 1);
        LocalDate periodEnd = LocalDate.of(2023, 12, 31);
        TransactionReportGenerator.printLargestAndSmallestExpenses(
                periodStart,
                periodEnd,
                TransactionAnalyzer.findLargestExpenseInPeriod(transactions, periodStart, periodEnd),
                TransactionAnalyzer.findSmallestExpenseInPeriod(transactions, periodStart, periodEnd)
        );
        System.out.println();

        TransactionReportGenerator.printExpensesByCategoryReport(
                TransactionAnalyzer.calculateExpensesByCategory(transactions));
        System.out.println();
        TransactionReportGenerator.printExpensesByMonthReport(
                TransactionAnalyzer.calculateExpensesByMonth(transactions));
    }
}
