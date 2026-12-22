package com.ua.part1_intro;

import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

import com.ua.model.Transaction;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Частина 1. Порівняння традиційного підходу (Java 7) та Stream API:
 * відфільтрувати транзакції GROCERY, відсортувати за спаданням суми, зібрати їх id.
 */
public class Java7VsStreamExample {

    public static void main(String[] args) {
        List<Transaction> transactions = List.of(
                new Transaction(1, Transaction.GROCERY, new BigDecimal("120")),
                new Transaction(2, Transaction.ELECTRONICS, new BigDecimal("999")),
                new Transaction(3, Transaction.GROCERY, new BigDecimal("50")),
                new Transaction(4, Transaction.GROCERY, new BigDecimal("300")));

        System.out.println("Java 7:       " + java7(transactions));
        System.out.println("Stream API:   " + streamApi(transactions));
    }

    private static List<Integer> java7(List<Transaction> transactions) {
        List<Transaction> groceryTransactions = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getType() == Transaction.GROCERY) {
                groceryTransactions.add(t);
            }
        }
        Collections.sort(groceryTransactions, new Comparator<Transaction>() {
            public int compare(Transaction t1, Transaction t2) {
                return t2.getValue().compareTo(t1.getValue());
            }
        });
        List<Integer> transactionIds = new ArrayList<>();
        for (Transaction t : groceryTransactions) {
            transactionIds.add(t.getId());
        }
        return transactionIds;
    }

    private static List<Integer> streamApi(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == Transaction.GROCERY)
                .sorted(comparing(Transaction::getValue).reversed())
                .map(Transaction::getId)
                .collect(toList());
    }
}
