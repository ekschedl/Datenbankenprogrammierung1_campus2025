
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        DBHelper myHelper = new DBHelper();
        myHelper.connectToDatabase();  // Öffnen
        menu(myHelper);  // Alle Aktionen laufen über eine offene Connection
        myHelper.closeDatabaseConnection();  // Schließen
        System.out.println("Programm beendet.");
    }

    private static void menu(DBHelper db) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Ihre Auswahl: ");
            int choice = readInt(scanner);

            try {
                switch (choice) {
                    case 1 -> db.showAllGuests();
                    case 2 -> db.showAllRooms();
                    case 3 -> db.showAllBookings();
                    case 4 -> db.createTableHotel();

                    //DefaultHotel initial einfügen
                    case 5 -> db.insertDefaultHotel();
                    // Gast einfügen – interaktiv
                    case 6 -> {
                        System.out.print("Vorname: ");
                        String name = scanner.nextLine();
                        System.out.print("Nachname: ");
                        String lastname = scanner.nextLine();
                        System.out.print("Email: ");
                        String email = scanner.nextLine();
                        System.out.print("Guthaben in Euro: ");
                        double balanceEuro = readDouble(scanner);

                        Guest myNewGast = new Guest(0, name, lastname, email, balanceEuro);
                        int id = db.insertNewGuest(myNewGast);

                        if (id > 0) {
                            System.out.println("Neuer Gast  mit ID = " + id + " eingefügt");
                        }
                    }

                    // Gast einfügen – hardcode
                    case 7 -> {
                        Guest myNewGast = new Guest(0, "Marco", "Polo", "polo@mail.com", 5555.0);
                        int id = db.insertNewGuest(myNewGast);
                        if (id > 0) {
                            System.out.println("Neuer Gast  mit ID = " + id + " eingefügt");
                        }
                    }

                    //Buchung hinzufügen
                    case 8 -> {
                        System.out.println("Buchung hinzufügen, bitte eingeben: ");
                        System.out.print("Gast-ID: ");
                        int guestId = readInt(scanner);

                        System.out.print("Zimmer-ID: ");
                        int roomId = readInt(scanner);

                        System.out.print("Von (YYYY-MM-DD): ");
                        String from = scanner.nextLine().trim();

                        System.out.print("Bis (YYYY-MM-DD): ");
                        String to = scanner.nextLine().trim();

                        System.out.print("Haustiere? (j/n): ");
                        boolean pets = scanner.nextLine().trim().equalsIgnoreCase("j");

                        int rows = db.insertBooking(guestId, roomId, from, to, pets);
                        System.out.println(rows > 0 ? "Buchung angelegt" :  "Buchung NICHT angelegt");

                    }
                    //  Gast aktualisieren - interaktiv
                    case 9 -> {
                        System.out.print("Gast-ID zum Aktualisieren: ");
                        int id = readInt(scanner);

                        Guest g = db.getGuestById(id);
                        if (g == null) {
                            System.out.println("Kein Gast mit dieser ID.");
                            break;
                        }
                        // Eingaben abfragen und prüfen, ob sich etwas geändert hat
                        Guest gastZumUpdate = db.prepareGuestUpdate(scanner, g);
                        if (gastZumUpdate == null) {
                            // keine Änderung – einfach ins Menü zurück
                            break;
                        }
                        // Jetzt wirklich updaten
                        int rows = db.updateGuestInDb(gastZumUpdate);
                        System.out.println(rows > 0 ? "Gast aktualisiert." : "Gast nicht geändert.");
                    }

                    //List aller Gäste bekommen - getArrayList<Guest> alleGaeste
                    case 10 -> {
                        ArrayList<Guest> alle = db.getAllGuests();
                        if (alle.isEmpty()) {
                            System.out.println("Keine Gäste vorhanden.");
                        } else {
                            System.out.println(Guest.header());
                            for (Guest g : alle) System.out.println(g);
                        }
                    }

                    // ZimmerPreis Durchschnitt
                    case 11 -> {
                        double avg = db.getAveragePriceOfAllRooms();
                        System.out.printf("Durchschnittspreis aller Zimmer: %.2f €%n", avg);
                    }

                    //Gast mit der längster Buchung
                    case 12 -> {
                        Guest guestWithLongestBooking = db.getGuestWithLongestBooking();
                        if (guestWithLongestBooking != null) {
                            System.out.println(Guest.header());
                            System.out.println(guestWithLongestBooking);
                        } else {
                            System.out.println("Keine Buchungen gefunden.");
                        }
                    }
                    // Gast nach ID löschen
                    case 13 -> {
                        System.out.print("Gast-ID zum Löschen: ");
                        int id = readInt(scanner);

                        Guest g = db.getGuestById(id);
                        if (g == null) {
                            System.out.println("Kein Gast mit dieser ID.");
                            break;
                        }

                        System.out.println("Zu löschender Gast:");
                        System.out.println(Guest.header());
                        System.out.println(g);

                        int rows = db.deleteGuestById(id);
                        System.out.println(rows > 0 ? "Gast gelöscht." : "Gast konnte nicht gelöscht werden.");
                    }

                    //Metadaten
                    case 14 -> db.printMetadata();

                    //Transaktion hardcode
                    case 15 -> db.guestPayHotel(2, 100);

                    //Transaktion interaktive
                    case 16 -> {
                        System.out.print("Gast-ID für Zahlung: ");
                        int gid = readInt(scanner);

                        System.out.print("Betrag (Euro): ");
                        double betrag = readDouble(scanner);

                        db.guestPayHotel(gid, betrag);
                    }

                    //Beenden
                    case 17 -> running = false;

                    default -> System.out.println("Ungültige Auswahl!");
                }
            } catch (Exception e) {
                System.err.println("Fehler: " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println(Color.YELLOW_BRIGHT + "\nHotel Verwaltung Menü:" + Color.RESET);

        System.out.println(Color.BLUE_BRIGHT + "(1)" + Color.RESET + " Alle Gäste anzeigen");
        System.out.println(Color.BLUE_BRIGHT + "(2)" + Color.RESET + " Alle Zimmer anzeigen");
        System.out.println(Color.BLUE_BRIGHT + "(3)" + Color.RESET + " Alle Buchungen anzeigen");
        System.out.println(Color.YELLOW_BRIGHT + "(4)" + Color.RESET + " Tabelle Hotel erstellen");

        System.out.println(Color.GREEN_BRIGHT + "(5)" + Color.RESET + " DefaultHotel initial einfügen - Hardcode");
        System.out.println(Color.GREEN_BRIGHT + "(6)" + Color.RESET + " Neuen Gast einfügen - via Konsole");
        System.out.println(Color.GREEN_BRIGHT + "(7)" + Color.RESET + " Neuen Gast einfügen - via Methode");
        System.out.println(Color.GREEN_BRIGHT + "(8)" + Color.RESET + " Neue Buchung hinzufügen");

        System.out.println(Color.PURPLE + "(9)" + Color.RESET + " Gast aktualisieren - via Konsole");
        System.out.println(Color.PURPLE + "(10)" + Color.RESET + " Alle Gäste (ArrayList<Guest>) anzeigen");
        System.out.println(Color.PURPLE + "(11)" + Color.RESET + " Durchschnittspreis aller Zimmer berechnen");

        System.out.println(Color.PURPLE + "(12)" + Color.RESET + " Gast mit längster Buchung");
        System.out.println(Color.RED_BRIGHT + "(13)" + Color.RESET + " Gast löschen");
        System.out.println(Color.YELLOW_BRIGHT + "(14)" + Color.RESET + " Metadaten anzeigen");

        System.out.println(Color.GREEN_BRIGHT + "(15)" + Color.RESET + " Transaktion (Hardcode: Gast zahlt Hotel)");
        System.out.println(Color.GREEN_BRIGHT + "(16)" + Color.RESET + " Transaktion (interaktiv: Gast zahlt Hotel)");

        System.out.println(Color.RED_BRIGHT + "(17)" + Color.RESET + " Programm beenden");

    }

    // Eingabe-Helper
    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Bitte Zahl eingeben: ");
            sc.nextLine();
        }
        int val = sc.nextInt();
        sc.nextLine(); // Puffer leeren
        return val;
    }

    private static double readDouble(Scanner sc) {
        while (true) {
            String input = sc.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Ungültige Zahl! Bitte nochmal eingeben (z.B. 123.45): ");
            }
        }
    }

}

/*Was sind Metadaten?

Metadaten sind Daten über Daten. In relationalen Datenbanken beschreiben sie die Struktur der gespeicherten Daten:
	•	Welche Tabellen gibt es?
	•	Welche Spaltennamen, Datentypen und Constraints (NOT NULL, UNIQUE, CHECK …) haben diese Spalten?
	•	Welche Primärschlüssel, Fremdschlüssel und Indizes existieren?
	•	Informationen über den Datenbanktreiber (Name, Version), den Benutzer oder die Verbindung.

In JDBC können Metadaten über zwei Hauptklassen abgefragt werden:
	•	DatabaseMetaData → Infos über die Datenbank selbst (Tabellen, Spalten, Treiberdaten, Benutzer, etc.)
	•	ResultSetMetaData → Infos über das Ergebnis einer Abfrage (z. B. Anzahl Spalten, Spaltennamen, Typen).

	Anwendungsmöglichkeit

Eine sinnvolle Anwendung besteht darin, dass ein Programm dynamisch die Datenbankstruktur ausliest, ohne dass die Tabellendefinitionen
fest im Code stehen müssen. Dadurch können Programme robuster, flexibler und teilweise „selbst-erklärend“ werden.

Beispiel:
Ein Admin-Tool soll alle Tabellen mit ihren Spalten und Datentypen anzeigen.
Dafür reicht es, die Metadaten der Datenbank abzufragen:*/