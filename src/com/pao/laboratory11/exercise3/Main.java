package com.pao.laboratory11.exercise3;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<Transaction> data = List.of(
                new Transaction(1, new BigDecimal("1200.00"), LocalDate.of(2026, 5, 1),  "RO", "WEB"),
                new Transaction(2, new BigDecimal("90.00"),   LocalDate.of(2026, 5, 1),  "RU", "ATM"),
                new Transaction(3, new BigDecimal("6000.00"), LocalDate.of(2026, 5, 2),  "NG", "APP"),
                new Transaction(4, new BigDecimal("500.00"),  LocalDate.of(2026, 5, 3),  "RO", "WEB"),
                new Transaction(5, new BigDecimal("300.00"),  LocalDate.of(2026, 6, 1),  "DE", "ATM"),
                new Transaction(6, new BigDecimal("4500.00"), LocalDate.of(2026, 6, 2),  "RU", "CRYPTO"),
                new Transaction(7, new BigDecimal("75.00"),   LocalDate.of(2026, 6, 3),  "RO", "APP"),
                new Transaction(8, new BigDecimal("1200.00"), LocalDate.of(2026, 6, 4),  "DE", "WEB")
        );

        Snapshot snap = data.stream().collect(CustomCollectors.toSnapshot(5));

        // Interogare 1: top tranzactii (din snapshot)
        System.out.println("=== Top tranzactii ===");
        snap.getTopTransactions().forEach(System.out::println);

        // Interogare 2: total pe tari (desc)
        System.out.println("\n=== Total: " + snap.getTotalAmount() + " ===");
        snap.getCountByCountry().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));

        // Interogare 3: canale ordonate dupa numar
        System.out.println("\n=== Canale ===");
        snap.getCountByChannel().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));
    }
}
