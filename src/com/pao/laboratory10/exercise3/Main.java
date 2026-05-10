package com.pao.laboratory10.exercise3;

import com.pao.laboratory10.exercise1.TipTranzactie;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // Vezi Readme.md pentru cerințe

        List<TranzactieStream> tranzactii = Arrays.asList(
                new TranzactieStream(1, 1500.00, "2024-01-15", TipTranzactie.CREDIT, "RO01SRC1"),
                new TranzactieStream(2, 750.50, "2024-01-22", TipTranzactie.DEBIT, "RO02SRC2"),
                new TranzactieStream(3, 200.00, "2024-02-05", TipTranzactie.CREDIT, "RO01SRC1"),
                new TranzactieStream(4, 1200.00, "2024-02-18", TipTranzactie.DEBIT, "RO03SRC3"),
                new TranzactieStream(5, 500.00, "2024-03-10", TipTranzactie.CREDIT, "RO02SRC2"),
                new TranzactieStream(6, 300.00, "2024-03-22", TipTranzactie.DEBIT, "RO04SRC4"),
                new TranzactieStream(7, 2200.00, "2024-04-03", TipTranzactie.CREDIT, "RO05SRC5"),
                new TranzactieStream(8, 80.00, "2024-04-12", TipTranzactie.DEBIT, "RO01SRC1"),
                new TranzactieStream(9, 950.75, "2024-02-27", TipTranzactie.CREDIT, "RO03SRC3"),
                new TranzactieStream(10, 430.25, "2024-03-29", TipTranzactie.DEBIT, "RO02SRC2")
        );

        System.out.println("1. Tranzactii CREDIT");
        tranzactii.stream()
                .filter(tranzactie -> tranzactie.getTip() == TipTranzactie.CREDIT)
                .forEach(System.out::println);

        System.out.println();
        System.out.println("2. Total procesat");
        double totalProcesat = tranzactii.stream()
                .mapToDouble(TranzactieStream::getSuma)
                .sum();
        System.out.printf(Locale.US, "Total procesat: %.2f RON%n", totalProcesat);

        System.out.println();
        System.out.println("3. Total pe luna");
        Map<String, Double> totalPeLuna = tranzactii.stream()
                .collect(Collectors.groupingBy(
                        TranzactieStream::getLuna,
                        TreeMap::new,
                        Collectors.summingDouble(TranzactieStream::getSuma)
                ));
        totalPeLuna.forEach((luna, total) ->
                System.out.printf(Locale.US, "%s: %.2f RON%n", luna, total));

        System.out.println();
        System.out.println("4. Top 3 tranzactii");
        System.out.println("Top 3 tranzactii:");
        tranzactii.stream()
                .sorted(Comparator.comparingDouble(TranzactieStream::getSuma).reversed())
                .limit(3)
                .forEach(System.out::println);

        System.out.println();
        System.out.println("5. Conturi sursa unice");
        List<String> conturiSursa = tranzactii.stream()
                .map(TranzactieStream::getContSursa)
                .distinct()
                .collect(Collectors.toList());
        System.out.println("Conturi sursa unice: " + conturiSursa);

        System.out.println();
        System.out.println("6. Suma medie");
        double sumaMedie = tranzactii.stream()
                .mapToDouble(TranzactieStream::getSuma)
                .average()
                .orElse(0.0);
        System.out.printf(Locale.US, "Suma medie: %.2f RON%n", sumaMedie);

        System.out.println();
        System.out.println("7. Extrase de cont lunare");
        Map<String, List<TranzactieStream>> tranzactiiPeLuna = tranzactii.stream()
                .collect(Collectors.groupingBy(
                        TranzactieStream::getLuna,
                        TreeMap::new,
                        Collectors.toList()
                ));
        tranzactiiPeLuna.forEach((luna, lista) -> {
            double total = lista.stream()
                    .mapToDouble(TranzactieStream::getSuma)
                    .sum();
            System.out.printf(Locale.US,
                    "EXTRAS DE CONT - %s: %d tranzactii, total: %.2f RON%n",
                    luna, lista.size(), total);
        });
    }

    private static class TranzactieStream {
        private final int id;
        private final double suma;
        private final String data;
        private final TipTranzactie tip;
        private final String contSursa;

        TranzactieStream(int id, double suma, String data, TipTranzactie tip, String contSursa) {
            this.id = id;
            this.suma = suma;
            this.data = data;
            this.tip = tip;
            this.contSursa = contSursa;
        }

        double getSuma() {
            return suma;
        }

        String getData() {
            return data;
        }

        TipTranzactie getTip() {
            return tip;
        }

        String getContSursa() {
            return contSursa;
        }

        String getLuna() {
            return data.substring(0, 7);
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "[%d] %s %s: %.2f RON | %s",
                    id, data, tip, suma, contSursa);
        }
    }
}
