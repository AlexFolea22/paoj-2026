package com.pao.laboratory10.exercise2;

import com.pao.laboratory10.exercise1.TipTranzactie;
import com.pao.laboratory10.exercise1.Tranzactie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;

public class Main {
    public static void main(String[] args) {
        // TODO: Implementează conform Readme.md
        //
        // 1. Citește N din stdin, apoi cele N tranzacții (id suma data tip) — pot exista duplicate de id
        //    Stochează-le toate într-un ArrayList<Tranzactie> (cu duplicate, ordine inserare)
        //
        // 2. Procesează comenzile din stdin până la EOF:
        //
        //   UNIQUE_IDS      → LinkedHashSet<Integer> cu id-urile în ordinea primei apariții
        //                     afișează: "IDs unice (N): [1, 2, 3, ...]"
        //
        //   MONTHLY_REPORT  → TreeMap<String, ...> grupat pe yyyy-MM (substring 0-7 din data)
        //                     pentru fiecare lună, sumele CREDIT și DEBIT
        //                     format: "yyyy-MM: CREDIT X.XX RON, DEBIT Y.YY RON"
        //
        //   TOP n           → primele n tranzacții după suma descrescătoare (nu modifică lista)
        //                     afișează "Top n:" urmat de n linii
        //
        //   SORT_ASC        → Collections.sort cu suma crescătoare; afișează lista sortată
        //   SORT_DESC       → Collections.sort cu suma descrescătoare; afișează lista sortată
        //   REVERSE         → Collections.reverse; afișează lista
        //   MIN_MAX         → Collections.min/max după suma
        //                     "MIN: [id] data tip: suma RON"
        //                     "MAX: [id] data tip: suma RON"
        //
        //   CME_DEMO        → încearcă for(t : lista) lista.remove(t) în try-catch
        //                     afișează "ConcurrentModificationException prins: modificare in iteratie detectata."
        //
        // Format linie tranzacție: [id] data tip: suma RON
        //   Ex: [1] 2024-01-15 CREDIT: 1500.00 RON

        Scanner scanner = new Scanner(System.in);
        List<Tranzactie> tranzactii = new ArrayList<>();

        if (!scanner.hasNextInt()) {
            return;
        }

        int n = scanner.nextInt();
        for (int i = 0; i < n; i++) {
            tranzactii.add(citesteTranzactie(scanner));
        }

        while (scanner.hasNext()) {
            String comanda = scanner.next();

            switch (comanda) {
                case "UNIQUE_IDS":
                    afiseazaIduriUnice(tranzactii);
                    break;
                case "MONTHLY_REPORT":
                    afiseazaRaportLunar(tranzactii);
                    break;
                case "TOP":
                    afiseazaTop(tranzactii, scanner.nextInt());
                    break;
                case "SORT_ASC":
                    Collections.sort(tranzactii, Comparator.comparingDouble(Tranzactie::getSuma));
                    afiseazaTranzactii(tranzactii);
                    break;
                case "SORT_DESC":
                    Collections.sort(tranzactii, Comparator.comparingDouble(Tranzactie::getSuma).reversed());
                    afiseazaTranzactii(tranzactii);
                    break;
                case "REVERSE":
                    Collections.reverse(tranzactii);
                    afiseazaTranzactii(tranzactii);
                    break;
                case "MIN_MAX":
                    afiseazaMinMax(tranzactii);
                    break;
                case "CME_DEMO":
                    demonstreazaConcurrentModification(tranzactii);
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

    private static void afiseazaIduriUnice(List<Tranzactie> tranzactii) {
        Set<Integer> iduriUnice = new LinkedHashSet<>();

        for (Tranzactie tranzactie : tranzactii) {
            iduriUnice.add(tranzactie.getId());
        }

        System.out.println("IDs unice (" + iduriUnice.size() + "): " + iduriUnice);
    }

    private static void afiseazaRaportLunar(List<Tranzactie> tranzactii) {
        TreeMap<String, double[]> raport = new TreeMap<>();

        for (Tranzactie tranzactie : tranzactii) {
            String luna = tranzactie.getData().substring(0, 7);
            double[] sume = raport.computeIfAbsent(luna, cheie -> new double[2]);

            if (tranzactie.getTip() == TipTranzactie.CREDIT) {
                sume[0] += tranzactie.getSuma();
            } else {
                sume[1] += tranzactie.getSuma();
            }
        }

        for (String luna : raport.keySet()) {
            double[] sume = raport.get(luna);
            System.out.printf(Locale.US, "%s: CREDIT %.2f RON, DEBIT %.2f RON%n",
                    luna, sume[0], sume[1]);
        }
    }

    private static void afiseazaTop(List<Tranzactie> tranzactii, int n) {
        List<Tranzactie> copie = new ArrayList<>(tranzactii);
        Collections.sort(copie, Comparator.comparingDouble(Tranzactie::getSuma).reversed());

        System.out.println("Top " + n + ":");
        afiseazaTranzactii(copie.subList(0, Math.min(n, copie.size())));
    }

    private static void afiseazaMinMax(List<Tranzactie> tranzactii) {
        if (tranzactii.isEmpty()) {
            return;
        }

        Comparator<Tranzactie> comparatorSuma = Comparator.comparingDouble(Tranzactie::getSuma);
        System.out.println("MIN: " + Collections.min(tranzactii, comparatorSuma));
        System.out.println("MAX: " + Collections.max(tranzactii, comparatorSuma));
    }

    private static void demonstreazaConcurrentModification(List<Tranzactie> tranzactii) {
        try {
            for (Tranzactie tranzactie : tranzactii) {
                tranzactii.remove(tranzactie);
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("ConcurrentModificationException prins: modificare in iteratie detectata.");
        }
    }

    private static void afiseazaTranzactii(List<Tranzactie> tranzactii) {
        for (Tranzactie tranzactie : tranzactii) {
            System.out.println(tranzactie);
        }
    }
}
