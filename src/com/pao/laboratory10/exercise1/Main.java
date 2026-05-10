package com.pao.laboratory10.exercise1;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // TODO: Implementează conform Readme.md
        //
        // Folosește LinkedList<Tranzactie> ca structură internă.
        // Citește comenzi din stdin până la EOF:
        //
        //   ENQUEUE id suma data tip   → addLast  (niciun output)
        //   DEQUEUE                    → removeFirst sau "Coada goala."
        //                                format: "Procesat: [id] data tip: suma RON"
        //   PUSH id suma data tip      → addFirst  (niciun output)
        //   POP                        → removeFirst sau "Coada goala."
        //                                format: "Extras: [id] data tip: suma RON"
        //   REMOVE_DEBIT               → Iterator.remove() pe toate DEBIT
        //                                afișează "Eliminat N tranzactii DEBIT."
        //   REMOVE_BELOW threshold     → Iterator.remove() pe suma < threshold
        //                                afișează "Eliminat N tranzactii sub threshold RON."
        //   PRINT                      → afișează toate, câte una pe linie
        //   SIZE                       → "Dimensiune coada: N"
        //
        // Format linie tranzacție: [id] data tip: suma RON
        //   Ex: [1] 2024-01-10 CREDIT: 500.00 RON

        Scanner scanner = new Scanner(System.in);
        LinkedList<Tranzactie> coada = new LinkedList<>();

        while (scanner.hasNext()) {
            String comanda = scanner.next();

            switch (comanda) {
                case "ENQUEUE":
                    coada.addLast(citesteTranzactie(scanner));
                    break;
                case "DEQUEUE":
                    if (coada.isEmpty()) {
                        System.out.println("Coada goala.");
                    } else {
                        System.out.println("Procesat: " + coada.removeFirst());
                    }
                    break;
                case "PUSH":
                    coada.addFirst(citesteTranzactie(scanner));
                    break;
                case "POP":
                    if (coada.isEmpty()) {
                        System.out.println("Coada goala.");
                    } else {
                        System.out.println("Extras: " + coada.removeFirst());
                    }
                    break;
                case "REMOVE_DEBIT":
                    System.out.println("Eliminat " + eliminaDebit(coada) + " tranzactii DEBIT.");
                    break;
                case "REMOVE_BELOW":
                    double prag = Double.parseDouble(scanner.next());
                    System.out.printf(Locale.US,
                            "Eliminat %d tranzactii sub %.2f RON.%n",
                            eliminaSubPrag(coada, prag), prag);
                    break;
                case "PRINT":
                    for (Tranzactie tranzactie : coada) {
                        System.out.println(tranzactie);
                    }
                    break;
                case "SIZE":
                    System.out.println("Dimensiune coada: " + coada.size());
                    break;
                default:
                    break;
            }
        }
    }

    private static Tranzactie citesteTranzactie(Scanner scanner) {
        int id = Integer.parseInt(scanner.next());
        double suma = Double.parseDouble(scanner.next());
        String data = scanner.next();
        TipTranzactie tip = TipTranzactie.valueOf(scanner.next());

        return new Tranzactie(id, suma, data, tip);
    }

    private static int eliminaDebit(LinkedList<Tranzactie> coada) {
        int numarEliminate = 0;
        Iterator<Tranzactie> iterator = coada.iterator();

        while (iterator.hasNext()) {
            Tranzactie tranzactie = iterator.next();

            if (tranzactie.getTip() == TipTranzactie.DEBIT) {
                iterator.remove();
                numarEliminate++;
            }
        }

        return numarEliminate;
    }

    private static int eliminaSubPrag(LinkedList<Tranzactie> coada, double prag) {
        int numarEliminate = 0;
        Iterator<Tranzactie> iterator = coada.iterator();

        while (iterator.hasNext()) {
            Tranzactie tranzactie = iterator.next();

            if (tranzactie.getSuma() < prag) {
                iterator.remove();
                numarEliminate++;
            }
        }

        return numarEliminate;
    }
}
