Hotelverwaltung (Java • JDBC • SQLite)

Technologien: Java, JDBC, SQLite
DB-Datei: Hotel.db
Einstiegspunkt: Main.java → menu(DBHelper db)
DB-Zugriff: DBHelper.java

Start & Setup
	1.	SQLite-JDBC in den Classpath legen (z. B. sqlite-jdbc-<version>.jar).
	2.	Pfad zur DB in DBHelper.connectToDatabase() anpassen: var url = "jdbc:sqlite:/Pfad/zu.../Hotel.db";
    3.	Programm starten → Menü bedienen.

Datenbankmodell (Kurzüberblick)
	•	guests
guest_id INTEGER PK AUTOINCREMENT • name TEXT NOT NULL • lastname TEXT NOT NULL • email TEXT NOT NULL • balance_euro REAL NOT NULL DEFAULT 0.0 CHECK(balance_euro >= 0)
	•	rooms
room_id INTEGER PK AUTOINCREMENT • room_number TEXT UNIQUE NOT NULL • category TEXT • description TEXT • capacity INTEGER CHECK(capacity > 0) • price_per_night REAL CHECK(price_per_night >= 0)
	•	bookings
booking_id INTEGER PK AUTOINCREMENT • guest_id INTEGER FK→guests • room_id INTEGER FK→rooms • from_date TEXT • to_date TEXT • pets BOOLEAN
	•	hotel (für Transaktionen)
id INTEGER PK • name TEXT NOT NULL • balance_euro REAL NOT NULL DEFAULT 0.0

Eindeutige Emails, normalisiert (NOCASE + Trim):
CREATE UNIQUE INDEX IF NOT EXISTS uq_email_norm
ON guests (lower(trim(email)));


Mini-Doku: Menüaktionen (Main.menu)
	•	(1–3) Anzeigen: rufen showAllGuests/Rooms/Bookings() auf.
	•	(4) DDL: createTableHotel().
	•	(5) Default-Hotel anlegen (Hardcode-Insert – eigene Methode in DBHelper oder per SQL an passender Stelle).
	•	(6) Interaktiver Gast-Insert → insertNewGuest(Guest).
	•	(7) Gast-Insert (Hardcode) → insertNewGuest(Guest).
	•	(8) Buchung hinzufügen → Eingaben per Scanner → insertBooking(...).
	•	(9) Gast aktualisieren (Konsole) → prepareGuestUpdate(...) + updateGuestInDb(...).
	•	(10) Liste aller Gäste → getAllGuests().
	•	(11) Aggregat (AVG) → getAveragePriceOfAllRooms().
	•	(12) Längste Buchung → getGuestWithLongestBooking().
	•	(13) Löschen → deleteGuestById(int).
	•	(14) Metadaten → printMetadata().
	•	(15) Transaktion (Hardcode) → guestPayHotel(1, 100).
	•	(16) Transaktion (interaktiv) → guestPayHotel(gid, betrag).
	•	(17) Beenden.



Methoden – Kurzbeschreibung (DBHelper)

Verbindungsmanagement

void connectToDatabase()
	•	Zweck: Stellt die JDBC-Verbindung zu Hotel.db her und aktiviert Foreign Keys.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: DriverManager.getConnection(...); PRAGMA foreign_keys = ON; konsolenfreundliche Fehlermeldung.

void closeDatabaseConnection()
	•	Zweck: Schließt die offene DB-Verbindung sauber.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: Prüft conn != null && !conn.isClosed(); gibt Status in der Konsole aus.

⸻

Anzeigen/Listen

void showAllGuests()
	•	Zweck: Liest alle Gäste und druckt sie tabellarisch.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: SELECT ... ORDER BY guest_id; sammelt in ArrayList<Guest> und druckt Guest.header() + jeden Datensatz.

void showAllRooms()
	•	Zweck: Liest alle Zimmer und druckt sie tabellarisch.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: SELECT ... ORDER BY room_id; Ausgabe mit Room.header().

void showAllBookings()
	•	Zweck: Liest alle Buchungen und zeigt sie mit Gast- und Zimmer-Infos.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: Holt für jede Zeile via getGuestById() / getRoomById() die Objekte (indirekter JOIN) und druckt Booking-Zeilen.

⸻

DDL

void createTableHotel()
	•	Zweck: Legt Tabelle hotel(id, name, balance_euro) an.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: Fängt „already exists“ hübsch ab und meldet es.

⸻

Insert/Update/Delete – Guests

int insertNewGuest(Guest neuerGast)
	•	Zweck: Fügt einen Gast ein und gibt die neue guest_id zurück.
	•	Parameter: neuerGast (Name, Lastname, Email, Balance)
	•	Rückgabe: neue ID (>0) bei Erfolg, sonst -1.
	•	Besonderheiten:
	•	Normalisiert Eingaben (trim, email.toLowerCase()), Validierung: keine leeren Strings, kein negatives Guthaben.
	•	PreparedStatement + RETURN_GENERATED_KEYS.
	•	Fehlertexte: UNIQUE (Email), CHECK (Balance), NOT NULL – sonst Originalmeldung.

Guest prepareGuestUpdate(Scanner sc, Guest g)
	•	Zweck: Interaktive Änderung eines Gast-Objekts im Speicher (Enter = unverändert).
	•	Parameter: Scanner sc, Guest g (bestehender Gast)
	•	Rückgabe: geändertes Guest oder null (wenn nichts geändert).
	•	Besonderheiten: Konvertiert Komma zu Punkt bei Guthaben; validiert Zahl; meldet „Keine Änderung – Update übersprungen.“

int updateGuestInDb(Guest g)
	•	Zweck: Persistiert Änderungen des Gasts in der DB.
	•	Parameter: Guest g (mit gültiger guestId)
	•	Rückgabe: betroffene Zeilen (0/1).
	•	Besonderheiten: UPDATE ... WHERE guest_id=?; fängt CHECK-Fehler (negatives Guthaben) ab und meldet verständlich.

int deleteGuestById(int guestId)
	•	Zweck: Löscht einen Gast per Primärschlüssel.
	•	Parameter: guestId
	•	Rückgabe: betroffene Zeilen (0/1).
	•	Besonderheiten: Meldet Fehler farbig in der Konsole.

⸻

Buchungen

int insertBooking(int guestId, int roomId, String fromDate, String toDate, boolean pets)
	•	Zweck: Fügt eine Buchung dynamisch ein.
	•	Parameter: guestId, roomId, fromDate (YYYY-MM-DD), toDate (YYYY-MM-DD), pets
	•	Rückgabe: 1 bei Erfolg, sonst 0.
	•	Besonderheiten: PreparedStatement; konsolenfreundliche Fehlermeldung bei Constraint-Verstößen (z. B. FK).

⸻

Aggregat/Reports

double getAveragePriceOfAllRooms()
	•	Zweck: Liefert den Durchschnittspreis aller Zimmer (SQL AVG).
	•	Parameter: –
	•	Rückgabe: Durchschnitt (0.0 als Fallback).
	•	Besonderheiten: Meldet „Keine Zimmer vorhanden…“ falls leer/Fehler.

Guest getGuestWithLongestBooking()
	•	Zweck: Liefert den Gast mit der längsten Buchungsdauer.
	•	Parameter: –
	•	Rückgabe: Guest oder null.
	•	Besonderheiten: SQL mit julianday(to) - julianday(from) + 1, ORDER BY ... DESC LIMIT 1; druckt Dauer in Tagen.

ArrayList<Guest> getAllGuests()
	•	Zweck: Gibt alle Gäste als Liste (für weitere Logik/Anzeige) zurück.
	•	Parameter: –
	•	Rückgabe: ArrayList<Guest> (ggf. leer).
	•	Besonderheiten: Reine Daten-Methode (kein Print außer Fehlerfall).

⸻

Metadaten

void printMetadata()
	•	Zweck: Zeigt DB-Produktname, Treiber, URL und alle Tabellen/Spalten mit Typen.
	•	Parameter: –
	•	Rückgabe: –
	•	Besonderheiten: Nutzt DatabaseMetaData.getTables() / getColumns().

⸻

Transaktion

boolean guestPayHotel(int guestId, double betrag)
	•	Zweck: Transaktion: Betrag > 0 wird vom Gast abgebucht und dem Hotel gutgeschrieben (atomar).
	•	Parameter: guestId, betrag (> 0)
	•	Rückgabe: true bei Erfolg (Commit), false bei Rollback/Fehler.
	•	Besonderheiten:
	•	Vorabprüfung betrag > 0.
	•	setAutoCommit(false) → UPDATE Gast ↓ und Hotel ↑ → commit(); bei Fehler rollback().
	•	Liest Vorher/Nachher-Salden und druckt sie.
	•	Voraussetzung: Hotel-Datensatz (id=1) existiert (per Menüpunkt „DefaultHotel einfügen“).

⸻

Lookups (Hilfsmethoden)

Guest getGuestById(int guestId)
	•	Zweck: Holt einen Gast per ID.
	•	Rückgabe: Guest oder null.
	•	Besonderheiten: PreparedStatement + ResultSet.

Room getRoomById(int roomId) (privat)
	•	Zweck: Holt ein Zimmer per ID (für Buchungsanzeige).
	•	Rückgabe: Room oder null.
	•	Besonderheiten: PreparedStatement + ResultSet.

⸻

Erfüllte Übungsaufgaben
	•	Aufgabe 1–2 – Schema & DML in SQL
Tabellenentwurf inkl. Datentypen/Constraints (NOT NULL, UNIQUE, CHECK, FK) und Beispiel-DML (INSERT/UPDATE/DELETE/SELECT/JOIN) – siehe SQL/Kommentare.
	•	Aufgabe 3 – Tabelle per JDBC erstellen
(4) createTableHotel() – DDL via Statement, „existiert bereits“-Behandlung.
	•	Aufgabe 4 – DML mit Objekten (Insert/Update/Delete)
Insert:
(6) interaktiv → insertNewGuest(Guest)
(7) vordefiniert → insertNewGuest(Guest)
→ nutzt PreparedStatement, getGeneratedKeys(), setzt guestId, Validierungen (leer/negativ), freundliche Fehlermeldungen (UNIQUE/CHECK/NOT NULL).
Update:
(9) interaktiv → prepareGuestUpdate(Scanner, Guest) + updateGuestInDb(Guest)
→ „Enter = unverändert“, Email-Normalisierung, klare Fehlertexte.
Delete:
(13) deleteGuestById(int) → Rückgabewert = gelöschte Zeilen (0/1).
	•	Aufgabe 5 – Abfragen inkl. WHERE/ORDER BY/JOIN
(1) showAllGuests() • (2) showAllRooms() • (3) showAllBookings()
→ showAllBookings() nutzt FK-Lookups (getGuestById, getRoomById) als indirekten JOIN für die Ausgabe.
	•	Aufgabe 6 – „ORM“-Listenmethode
(10) getAllGuests() → ArrayList<Guest> (für Ausgabe genutzt).
	•	Aufgabe 7 – Aggregatfunktionen
(11) getAveragePriceOfAllRooms() → AVG(price_per_night) (SQL)
(12) getGuestWithLongestBooking() → ORDER BY julianday(...) DESC LIMIT 1 (SQL)
	•	Aufgabe 8 – Transaktionen
(15) fix • (16) interaktiv → guestPayHotel(int guestId, double betrag)
Atomar: Gast-Guthaben ↓, Hotel-Saldo ↑; setAutoCommit(false), commit()/rollback(), finally → setAutoCommit(true).
Vorher/Nachher-Werte werden angezeigt. Betrag > 0 wird vorab geprüft. CHECK (negatives Guthaben) ⇒ Rollback & klare Meldung.
(Wichtig: Hotel-Datensatz per Menüpunkt 5 einmal anlegen, sonst „Hotel nicht gefunden“.)
	•	Aufgabe 9 – Metadaten
(14) printMetadata()
→ DatabaseMetaData: Produktname, Treiber, URL, alle Tabellen & Spalten inkl. Typen.

⸻