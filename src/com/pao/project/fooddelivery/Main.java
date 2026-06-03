package com.pao.project.fooddelivery;

import com.pao.project.fooddelivery.model.Adresa;
import com.pao.project.fooddelivery.model.Client;
import com.pao.project.fooddelivery.model.Produs;
import com.pao.project.fooddelivery.model.Restaurant;
import com.pao.project.fooddelivery.model.Review;
import com.pao.project.fooddelivery.model.Sofer;
import com.pao.project.fooddelivery.repository.ClientRepository;
import com.pao.project.fooddelivery.repository.ComandaRepository;
import com.pao.project.fooddelivery.repository.MeniuRepository;
import com.pao.project.fooddelivery.repository.ProdusRepository;
import com.pao.project.fooddelivery.repository.RestaurantRepository;
import com.pao.project.fooddelivery.repository.ReviewRepository;
import com.pao.project.fooddelivery.repository.SoferRepository;
import com.pao.project.fooddelivery.service.AuditService;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final ClientRepository clientRepo = new ClientRepository();
    private static final SoferRepository soferRepo = new SoferRepository();
    private static final RestaurantRepository restaurantRepo = new RestaurantRepository();
    private static final ProdusRepository produsRepo = new ProdusRepository();
    private static final MeniuRepository meniuRepo = new MeniuRepository();
    private static final ComandaRepository comandaRepo = new ComandaRepository();
    private static final ReviewRepository reviewRepo = new ReviewRepository();
    private static final AuditService audit = AuditService.getInstance();

    public static void main(String[] args) throws SQLException, IOException {
        DatabaseConnection.getInstance().initSchema();

        while (true) {
            afiseazaMeniu();
            String optiune = readStr("Alege: ");
            try {
                switch (optiune) {
                    case "1" -> adaugaClient();
                    case "2" -> adaugaSofer();
                    case "3" -> adaugaRestaurant();
                    case "4" -> adaugaProdusInMeniu();
                    case "5" -> listeazaRestaurante();
                    case "6" -> cautaDupaOras();
                    case "7" -> listeazaMeniu();
                    case "8" -> plaseazaComanda();
                    case "9" -> asigneazaSofer();
                    case "10" -> actualizeazaStatus();
                    case "11" -> comenziClient();
                    case "12" -> soferiSortati();
                    case "13" -> adaugaReview();
                    case "14" -> venitTotal();
                    case "99" -> incarcaDateDemo();
                    case "0" -> {
                        System.out.println("La revedere!");
                        return;
                    }
                    default -> System.out.println("Optiune invalida.");
                }
            } catch (Exception e) {
                System.out.println("Eroare: " + e.getMessage());
            }
        }
    }

    private static void afiseazaMeniu() {
        System.out.println("""

                ===== Food Delivery =====
                 1. Inregistreaza client
                 2. Inregistreaza sofer
                 3. Adauga restaurant
                 4. Adauga produs in meniu
                 5. Listeaza restaurante
                 6. Cauta restaurante dupa oras
                 7. Listeaza meniul unui restaurant
                 8. Plaseaza comanda
                 9. Asigneaza sofer
                10. Actualizeaza status comanda
                11. Comenzile unui client
                12. Soferi sortati dupa rating
                13. Adauga review
                14. Venit total
                99. Incarca date demo
                 0. Iesire""");
    }

    private static void adaugaClient() {
        int id = clientRepo.findAll().stream().mapToInt(Client::getId).max().orElse(0) + 1;
        String nume = readStr("nume: ");
        String prenume = readStr("prenume: ");
        String email = readStr("email: ");
        String telefon = readStr("telefon: ");
        clientRepo.save(new Client(id, nume, prenume, email, telefon, citesteAdresa()));
        audit.log("inregistreaza_client");
        System.out.println("Client adaugat cu id " + id + ".");
    }

    private static void adaugaSofer() {
        int id = soferRepo.findAll().stream().mapToInt(Sofer::getId).max().orElse(0) + 1;
        String nume = readStr("nume: ");
        String prenume = readStr("prenume: ");
        String telefon = readStr("telefon: ");
        String numarMasina = readStr("numar masina: ");
        double rating = readDouble("rating: ");
        soferRepo.save(new Sofer(id, nume, prenume, telefon, numarMasina, rating));
        audit.log("inregistreaza_sofer");
        System.out.println("Sofer adaugat cu id " + id + ".");
    }

    private static void adaugaRestaurant() {
        int id = restaurantRepo.findAll().stream().mapToInt(Restaurant::getId).max().orElse(0) + 1;
        String nume = readStr("nume: ");
        double rating = readDouble("rating: ");
        restaurantRepo.save(new Restaurant(id, nume, citesteAdresa(), rating));
        audit.log("adauga_restaurant");
        System.out.println("Restaurant adaugat cu id " + id + ".");
    }

    private static void adaugaProdusInMeniu() {
        int id = produsRepo.findAll().stream().mapToInt(Produs::getId).max().orElse(0) + 1;
        String nume = readStr("nume: ");
        String categorie = readStr("categorie: ");
        double pret = readDouble("pret: ");
        afiseazaRestaurante();
        int restaurantId = readInt("id restaurant: ");
        produsRepo.save(new Produs(id, nume, categorie, pret));
        meniuRepo.adaugaInMeniu(restaurantId, id);
        audit.log("adauga_produs_meniu");
        System.out.println("Produs adaugat in meniu cu id " + id + ".");
    }

    private static void listeazaRestaurante() {
        restaurantRepo.findAll().forEach(System.out::println);
        audit.log("listeaza_restaurante");
    }

    private static void cautaDupaOras() {
        String oras = readStr("oras: ");
        restaurantRepo.findAll().stream()
                .filter(r -> r.getAdresa().getOras().equalsIgnoreCase(oras))
                .forEach(System.out::println);
        audit.log("cauta_restaurante_oras");
    }

    private static void listeazaMeniu() {
        afiseazaRestaurante();
        int restaurantId = readInt("id restaurant: ");
        meniuRepo.produseRestaurant(restaurantId).forEach(System.out::println);
        audit.log("listeaza_meniu");
    }

    private static void plaseazaComanda() {
        int comandaId = comandaRepo.urmatorId();
        afiseazaClienti();
        int clientId = readInt("id client: ");
        afiseazaRestaurante();
        int restaurantId = readInt("id restaurant: ");
        afiseazaProduse();
        int nrProduse = readInt("cate produse: ");
        int[] produsIds = new int[nrProduse];
        int[] cantitati = new int[nrProduse];
        for (int i = 0; i < nrProduse; i++) {
            produsIds[i] = readInt("  id produs " + (i + 1) + ": ");
            cantitati[i] = readInt("  cantitate: ");
        }
        String metoda = readStr("metoda plata: ");
        comandaRepo.plaseazaComanda(comandaId, clientId, restaurantId, produsIds, cantitati, metoda);
        audit.log("plaseaza_comanda");
        System.out.println("Comanda plasata cu id " + comandaId + ".");
    }

    private static void asigneazaSofer() {
        afiseazaComenzi();
        int comandaId = readInt("id comanda: ");
        afiseazaSoferi();
        int soferId = readInt("id sofer: ");
        comandaRepo.asigneazaSofer(comandaId, soferId);
        audit.log("asigneaza_sofer");
        System.out.println("Sofer asignat.");
    }

    private static void actualizeazaStatus() {
        afiseazaComenzi();
        int comandaId = readInt("id comanda: ");
        String status = readStr("status nou (PLASATA/ACCEPTATA/IN_LIVRARE/LIVRATA/ANULATA): ");
        comandaRepo.actualizeazaStatus(comandaId, status);
        audit.log("actualizeaza_status");
        System.out.println("Status actualizat.");
    }

    private static void comenziClient() {
        afiseazaClienti();
        int clientId = readInt("id client: ");
        comandaRepo.comenziClient(clientId).forEach(System.out::println);
        audit.log("comenzi_client");
    }

    private static void soferiSortati() {
        List<Sofer> soferi = soferRepo.findAll();
        Collections.sort(soferi);
        soferi.forEach(System.out::println);
        audit.log("soferi_sortati");
    }

    private static void adaugaReview() {
        int id = reviewRepo.urmatorId();
        afiseazaClienti();
        int clientId = readInt("id client: ");
        afiseazaRestaurante();
        int restaurantId = readInt("id restaurant: ");
        Client client = clientRepo.findById(clientId).orElseThrow(() -> new RuntimeException("client inexistent"));
        Restaurant restaurant = restaurantRepo.findById(restaurantId).orElseThrow(() -> new RuntimeException("restaurant inexistent"));
        int nota = readInt("nota (1-5): ");
        String comentariu = readStr("comentariu: ");
        reviewRepo.save(new Review(id, client, restaurant, nota, comentariu));
        audit.log("adauga_review");
        System.out.println("Review adaugat.");
    }

    private static void venitTotal() {
        comandaRepo.totalPerComanda().forEach(System.out::println);
        System.out.println("Venit total platforma: " + comandaRepo.venitTotal());
        audit.log("venit_total");
    }

    private static void incarcaDateDemo() {
        clientRepo.save(new Client(1, "Popescu", "Ana", "ana@mail.com", "0711111111", new Adresa("Bucuresti", "Calea Victoriei", 10)));
        clientRepo.save(new Client(2, "Ionescu", "Mihai", "mihai@mail.com", "0722222222", new Adresa("Cluj", "Strada Memorandumului", 5)));
        clientRepo.save(new Client(3, "Georgescu", "Ioana", "ioana@mail.com", "0733333333", new Adresa("Bucuresti", "Bulevardul Unirii", 22)));
        clientRepo.save(new Client(4, "Stan", "Andrei", "andrei@mail.com", "0744444444", new Adresa("Iasi", "Strada Lapusneanu", 8)));

        soferRepo.save(new Sofer(10, "Dima", "Vlad", "0751111111", "B-100-PAO", 4.9));
        soferRepo.save(new Sofer(11, "Marin", "Elena", "0752222222", "CJ-200-PAO", 4.6));
        soferRepo.save(new Sofer(12, "Toma", "Radu", "0753333333", "B-300-PAO", 4.3));
        soferRepo.save(new Sofer(13, "Voicu", "Dana", "0754444444", "IS-400-PAO", 4.8));

        restaurantRepo.save(new Restaurant(100, "Sushi House", new Adresa("Bucuresti", "Strada Japoniei", 7), 4.8));
        restaurantRepo.save(new Restaurant(101, "Pizza Buna", new Adresa("Cluj", "Strada Napoca", 3), 4.5));
        restaurantRepo.save(new Restaurant(102, "Burger Town", new Adresa("Bucuresti", "Strada Americana", 14), 4.2));
        restaurantRepo.save(new Restaurant(103, "Salad Bar", new Adresa("Iasi", "Strada Verde", 2), 4.6));

        produsRepo.save(new Produs(1, "Salmon Roll", "Sushi", 45));
        produsRepo.save(new Produs(2, "Miso Soup", "Supa", 18));
        produsRepo.save(new Produs(3, "Pizza Margherita", "Pizza", 38));
        produsRepo.save(new Produs(4, "Tiramisu", "Desert", 22));
        produsRepo.save(new Produs(5, "Cheeseburger", "Burger", 30));
        produsRepo.save(new Produs(6, "Cartofi Prajiti", "Garnitura", 12));
        produsRepo.save(new Produs(7, "Caesar Salad", "Salata", 25));
        produsRepo.save(new Produs(8, "Lemonade", "Bautura", 10));

        meniuRepo.adaugaInMeniu(100, 1);
        meniuRepo.adaugaInMeniu(100, 2);
        meniuRepo.adaugaInMeniu(101, 3);
        meniuRepo.adaugaInMeniu(101, 4);
        meniuRepo.adaugaInMeniu(102, 5);
        meniuRepo.adaugaInMeniu(102, 6);
        meniuRepo.adaugaInMeniu(103, 7);
        meniuRepo.adaugaInMeniu(103, 8);

        comandaRepo.plaseazaComanda(1, 1, 100, new int[]{1, 2}, new int[]{2, 1}, "card");
        comandaRepo.plaseazaComanda(2, 2, 101, new int[]{3, 4}, new int[]{1, 2}, "cash");
        comandaRepo.plaseazaComanda(3, 3, 102, new int[]{5, 6}, new int[]{2, 2}, "card");

        comandaRepo.asigneazaSofer(1, 10);
        comandaRepo.asigneazaSofer(2, 11);
        comandaRepo.actualizeazaStatus(1, "LIVRATA");
        comandaRepo.actualizeazaStatus(2, "IN_LIVRARE");

        reviewRepo.save(new Review(1, clientRepo.findById(1).get(), restaurantRepo.findById(100).get(), 5, "Foarte bun."));
        reviewRepo.save(new Review(2, clientRepo.findById(2).get(), restaurantRepo.findById(101).get(), 4, "Livrare rapida."));

        System.out.println("Date demo incarcate.");
    }

    private static void afiseazaClienti() {
        System.out.println("Clienti disponibili:");
        clientRepo.findAll().forEach(c -> System.out.println("  " + c.getId() + " - " + c.getNume() + " " + c.getPrenume()));
    }

    private static void afiseazaRestaurante() {
        System.out.println("Restaurante disponibile:");
        restaurantRepo.findAll().forEach(r -> System.out.println("  " + r.getId() + " - " + r.getNume()));
    }

    private static void afiseazaSoferi() {
        System.out.println("Soferi disponibili:");
        soferRepo.findAll().forEach(s -> System.out.println("  " + s.getId() + " - " + s.getNume() + " " + s.getPrenume()));
    }

    private static void afiseazaProduse() {
        System.out.println("Produse disponibile:");
        produsRepo.findAll().forEach(p -> System.out.println("  " + p.getId() + " - " + p.getNume() + " (" + p.getPret() + ")"));
    }

    private static void afiseazaComenzi() {
        System.out.println("Comenzi existente:");
        comandaRepo.toateComenzile().forEach(c -> System.out.println("  " + c));
    }

    private static Adresa citesteAdresa() {
        String oras = readStr("oras: ");
        String strada = readStr("strada: ");
        int numar = readInt("numar: ");
        return new Adresa(oras, strada, numar);
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(sc.nextLine().trim());
    }

    private static String readStr(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
