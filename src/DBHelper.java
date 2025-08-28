import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Scanner;

public class DBHelper {
    private Connection conn;

    // Verbindung öffnen
    public void connectToDatabase() {
        var url = "jdbc:sqlite:/Users/kaaatkina/CAMPUS02_2025/DB_Programmierung1/HotelVerwaltung/Hotel/Hotel.db";
        try {
            conn = DriverManager.getConnection(url);
            try (Statement s = conn.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            }
            System.out.println("Verbindung zur SQLite DB hergestellt.");
        } catch (SQLException e) {
            System.out.println("Fehler beim Verbinden: " + e.getMessage());
        }
    }

    // Verbindung schließen
    public void closeDatabaseConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Verbindung geschlossen.");
            }
        } catch (SQLException e) {
            System.out.println("Fehler beim Schließen: " + e.getMessage());
        }
    }

    //1. Alle Gäste anzeigen
    public void showAllGuests() {
        if (conn == null) {
            System.err.println("Keine DB-Verbindung.");
            return;
        }

        String sql = "SELECT guest_id, name, lastname, email, balance_euro FROM guests ORDER BY guest_id";
        ArrayList<Guest> guests = new ArrayList<>();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Guest guest = new Guest(
                        rs.getInt("guest_id"),
                        rs.getString("name"),
                        rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getDouble("balance_euro")
                );
                guests.add(guest);  // <-- wichtig
            }

            if (guests.isEmpty()) {
                System.out.println("Keine Gäste vorhanden.");
            } else {
                System.out.println("\n------------------------");
                System.out.println("Alle Gäste:");
                System.out.println(Guest.header());
                for (Guest g : guests) System.out.println(g);
            }
            System.out.println("------------------------");


        } catch (SQLException e) {
            System.err.println("Fehler bei showAllGuests(): " + e.getMessage());
        }
    }

    // 2. Alle Zimmer anzeigen
    public void showAllRooms() {
        if (conn == null) {
            System.err.println("Keine DB-Verbindung.");
            return;
        }

        String sql = "SELECT room_id, room_number, category, description, capacity, price_per_night " +
                "FROM rooms ORDER BY room_id";

        ArrayList<Room> roomsList = new ArrayList<>();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getInt("capacity"),
                        rs.getDouble("price_per_night")
                );
                roomsList.add(room);
            }

            if (roomsList.isEmpty()) {
                System.out.println("Keine Zimmer vorhanden.");
            } else {
                System.out.println("\n------------------------");
                System.out.println("Alle Zimmer:");
                System.out.println(Room.header());
                for (Room r : roomsList) {
                    System.out.println(r);
                }
                System.out.println("------------------------");
            }

        } catch (SQLException e) {
            System.err.println("Fehler bei showRooms(): " + e.getMessage());
        }
    }

    // 3. Alle Buchungen anzeigen
    public void showAllBookings() {
        if (conn == null) {
            System.err.println("Keine DB-Verbindung.");
            return;
        }
        String sql = """
                    SELECT booking_id, guest_id, room_id, from_date, to_date, pets
                    FROM bookings
                    ORDER BY booking_id
                """;
        var list = new ArrayList<Booking>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int gid = rs.getInt("guest_id");
                int rid = rs.getInt("room_id");
                Guest guest = getGuestById(gid);   // Lookup
                Room room = getRoomById(rid);    // Lookup
                boolean pets = rs.getBoolean("pets");

                // Falls referentielle Integrität verletzt wäre (sollte mit FK OFF nie passieren):
                if (guest == null || room == null) continue;

                list.add(new Booking(
                        rs.getInt("booking_id"),
                        guest,
                        room,
                        rs.getString("from_date"),
                        rs.getString("to_date"),
                        pets
                ));
            }

            if (list.isEmpty()) {
                System.out.println("Keine Buchungen vorhanden.");
            } else {
                System.out.println("\n------------------------");
                System.out.println("Alle Buchungen:");
                System.out.println(Booking.header());
                for (Booking b : list) System.out.println(b);
                System.out.println("------------------------");
            }
        } catch (SQLException e) {
            System.err.println("Fehler bei showAllBookings(): " + e.getMessage());
        }
    }

    // 4. Tabelle Hotel erstellen
    public void createTableHotel() {
        String sql = """
                    CREATE TABLE hotel (
                      id           INTEGER PRIMARY KEY,
                      name         TEXT    NOT NULL,
                      balance_euro REAL    NOT NULL DEFAULT 0.0
                    )
                """;

        try (var stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("Tabelle 'hotel' wurde erstellt. Spalten: id, name, balance_euro");
        } catch (java.sql.SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
            if (msg.contains("already exists")) {
                System.err.println("Fehler: Tabelle 'hotel' existiert bereits.\n");
            } else {
                System.err.println("SQL-Fehler beim Erstellen von 'hotel': " + e.getMessage());
            }
        }
    }

    // 5 DefaultHotel initial einfügen
    public void insertDefaultHotel() {
        String sql = "INSERT OR IGNORE INTO hotel (id, name, balance_euro) " +
                "VALUES (1, 'Grand Java Hotel', 0.0)";

        try (Statement stmt = conn.createStatement()) {
            int rows = stmt.executeUpdate(sql);
            if (rows > 0) {
                System.out.println(Color.GREEN_BRIGHT +
                        "Hotel 'Grand Java Hotel' wurde erfolgreich angelegt." +
                        Color.RESET);
            } else {
                System.out.println(Color.RED_BRIGHT +
                        "Hotel existiert bereits – kein neues Insert." +
                        Color.RESET);
            }
        } catch (SQLException e) {
            System.out.println(Color.RED_BRIGHT +
                    "Fehler beim Einfügen des Hotels: " + e.getMessage() +
                    Color.RESET);
        }
    }
    // 6 & 7. Neuen Gast einfügen
    public int insertNewGuest(Guest neuerGast) {
        // Normalisieren
        String name = neuerGast.getName() == null ? "" : neuerGast.getName().trim();
        String lastname = neuerGast.getLastname() == null ? "" : neuerGast.getLastname().trim();
        String email = neuerGast.getEmail() == null ? "" : neuerGast.getEmail().trim().toLowerCase();
        double balance = neuerGast.getBalanceEuro();

        // zurück ins Objekt (damit Ausgabe konsistent ist)
        neuerGast.setName(name);
        neuerGast.setLastname(lastname);
        neuerGast.setEmail(email);

        // Java-Validierung - leere Strings sind NICHT NULL(nach ENTER- es ist nicht wie NULL und  constrains werden nicht verletzt
        //maximale Robustheit : dies und catch (SQLException e) lasse
        if (name.isBlank() || lastname.isBlank() || email.isBlank()) {
            System.out.println("Nicht hinzugefügt. Fehler: Vorname, Nachname und Email dürfen nicht leer sein!");
            return -1;
        }
        if (balance < 0) {
            System.out.println("Nicht hinzugefügt. Fehler: Guthaben darf nicht negativ sein!");
            return -1;
        }

        //Insert
        String sql = "INSERT INTO guests (name, lastname, email, balance_euro) VALUES (?, ?, ?, ?)";
        int newId = -99;

        try (PreparedStatement pStmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pStmt.setString(1, name);
            pStmt.setString(2, lastname);
            pStmt.setString(3, email);
            pStmt.setDouble(4, balance);

            int rows = pStmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = pStmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        newId = rs.getInt(1);
                        neuerGast.setGuestId(newId);
                        System.out.println(Guest.header());
                        System.out.println(neuerGast);
                    }
                }
            }
        } catch (SQLException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            String norm = msg.toLowerCase();
            String pretty;
            if (norm.contains("unique") && (norm.contains("guests.email") || norm.contains("uq_email_norm"))) {
                pretty = "Die Email-Adresse '" + email + "' existiert bereits!";
            } else if (norm.contains("check") && norm.contains("balance_euro")) {
                pretty = "Guthaben darf nicht negativ sein.";
            } else if (norm.contains("not null")) {
                pretty = "Pflichtfeld fehlt (z. B. Name, Nachname oder Email).";
            } else {
                pretty = msg; // Fallback
            }

            System.out.println(Color.RED_BRIGHT + "Fehler beim Einfügen: " + pretty + Color.RESET);
            return -1;// -1 falls fehlgeschlagen
        }
        return newId;
}

    //8 Buchung hinzufügen
    public int insertBooking(int guestId, int roomId, String fromDate, String toDate, boolean pets) {
        String sql = "INSERT INTO bookings (guest_id, room_id, from_date, to_date, pets) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ps.setInt(2, roomId);
            ps.setString(3, fromDate); // "YYYY-MM-DD"
            ps.setString(4, toDate);   // "YYYY-MM-DD"
            ps.setBoolean(5, pets);
            return ps.executeUpdate(); // 1 bei Erfolg
        } catch (SQLException e) {
            System.out.println(Color.RED_BRIGHT + "Fehler: " + e.getMessage() + Color.RESET);
            return 0;
        }
    }

    // 9 Gast updaten:
    // 9.1 zuerst Eingaben holen, Objekt aktualisieren, aber noch NICHT die DB
    public Guest prepareGuestUpdate(Scanner sc, Guest g) {
        if (g == null) return null;

        String oldName = g.getName();
        String oldLast = g.getLastname();
        String oldEmail = g.getEmail();
        double oldBal = g.getBalanceEuro();

        System.out.print("Aktueller Vorname (" + oldName + ") [Enter = unverändert]: ");
        String in = sc.nextLine().trim();
        if (!in.isBlank()) g.setName(in);

        System.out.print("Aktueller Nachname (" + oldLast + ") [Enter = unverändert]: ");
        in = sc.nextLine().trim();
        if (!in.isBlank()) g.setLastname(in);

        System.out.print("Aktuelle Email (" + oldEmail + ") [Enter = unverändert]: ");
        in = sc.nextLine().trim();
        if (!in.isBlank()) g.setEmail(in);

        System.out.print("Aktuelles Guthaben (" + oldBal + ") [Enter = unverändert]: ");
        String balStr = sc.nextLine().trim().replace(',', '.');
        if (!balStr.isBlank()) {
            try {
                g.setBalanceEuro(Double.parseDouble(balStr));
            } catch (NumberFormatException e) {
                System.out.println("Ungültige Zahl – Guthaben bleibt unverändert.");
            }
        }

        boolean changed =
                !g.getName().equals(oldName) ||
                        !g.getLastname().equals(oldLast) ||
                        !g.getEmail().equals(oldEmail) ||
                        Math.abs(g.getBalanceEuro() - oldBal) > 1e-9;

        if (!changed) {
            System.out.println("Keine Änderung – Update übersprungen.");
            return null;
        }

        return g;  // geändertes Objekt zurück
    }

    // 9 Gast updaten:
    // 9.2 dann Reines DB-Update
    public int updateGuestInDb(Guest g) {
        String sql = "UPDATE guests SET name=?, lastname=?, email=?, balance_euro=? WHERE guest_id=?";
        try (PreparedStatement pStmt = conn.prepareStatement(sql)) {
            pStmt.setString(1, g.getName());
            pStmt.setString(2, g.getLastname());
            pStmt.setString(3, g.getEmail());
            pStmt.setDouble(4, g.getBalanceEuro());
            pStmt.setInt(5, g.getGuestId());

            return pStmt.executeUpdate();
        } catch (SQLException e) {
            String msg = e.getMessage();
            if (msg.contains("CHECK constraint failed: balance_euro >= 0")) {
                msg = "Guthaben darf nicht negativ sein.";
            }
            System.out.println(Color.RED_BRIGHT + "Fehler beim Ändern eines Gasts: "
                    + msg + Color.RESET);
            return 0;
        }
    }


    // 10 List aller Gäste bekommen - getArrayList<Guest> alleGaeste
    public ArrayList<Guest> getAllGuests() {

        ArrayList<Guest> list = new ArrayList<>();
        String sql = "SELECT guest_id, name, lastname, email, balance_euro FROM guests ORDER BY guest_id";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Guest(
                        rs.getInt("guest_id"),
                        rs.getString("name"),
                        rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getDouble("balance_euro")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Fehler bei getAllGuests(): " + e.getMessage());
        }
        return list;
    }

    // 11 Durchschnittspreis aller Zimmer berechnen
    public double getAveragePriceOfAllRooms() {
        String sql = "SELECT AVG(price_per_night) AS avg_room_price FROM rooms";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("avg_room_price");
            }

        } catch (SQLException e) {
            System.err.println("Fehler bei getAveragePriceOfAllRooms(): " + e.getMessage());
        }
        System.out.println("Keine Zimmer vorhanden oder Fehler bei der Berechnung!");
        return 0.0; // Fallback
    }

    // 12 ast mit der längster Buchung
    public Guest getGuestWithLongestBooking() {
        String sql = """
                    SELECT
                      g.guest_id, g.name, g.lastname, g.email, g.balance_euro,
                      (julianday(b.to_date) - julianday(b.from_date) + 1) AS dauer_tage
                    FROM bookings b
                    JOIN guests g ON g.guest_id = b.guest_id
                    ORDER BY dauer_tage DESC
                    LIMIT 1
                """;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                System.out.printf("Längste Buchung: %d Tage (%s %s)%n",
                        rs.getInt("dauer_tage"),
                        rs.getString("name"),
                        rs.getString("lastname"));

                return new Guest(
                        rs.getInt("guest_id"),
                        rs.getString("name"),
                        rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getDouble("balance_euro")
                );
            }
        } catch (SQLException e) {
            System.err.println("Fehler bei getGuestWithLongestBooking(): " + e.getMessage());
        }
        return null;
    }

    // 13 Gast nach ID löschen
    public int deleteGuestById(int guestId) {
        String sql = "DELETE FROM guests WHERE guest_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            return ps.executeUpdate();  // gibt Anzahl gelöschter Zeilen zurück (0 oder 1)
        } catch (SQLException e) {
            System.out.println(Color.RED_BRIGHT + "Fehler beim Löschen des Gasts: " + e.getMessage() + Color.RESET);
            return 0;
        }
    }

    //14  Metadaten
    public void printMetadata() {
        try {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("DB-Produkt : " + md.getDatabaseProductName());
            System.out.println("Treiber    : " + md.getDriverName());
            System.out.println("URL        : " + md.getURL());

            try (ResultSet tables = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tName = tables.getString("TABLE_NAME");
                    System.out.println("- Tabelle: " + tName);
                    try (ResultSet cols = md.getColumns(null, null, tName, "%")) {
                        while (cols.next()) {
                            String cName = cols.getString("COLUMN_NAME");
                            String cType = cols.getString("TYPE_NAME");
                            System.out.println("   • " + cName + " : " + cType);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Fehler bei Metadaten: " + e.getMessage());
        }
    }

    // 15 & 16 . Transaktion
    public boolean guestPayHotel(int guestId, double betrag) {
        if (betrag <= 0) {
            System.out.println(Color.RED_BRIGHT +
                    "Ungültiger Betrag: Es muss ein positiver Wert überwiesen werden." +
                    Color.RESET);
            return false;
        }
        String sqlGastOld   = "SELECT balance_euro FROM guests WHERE guest_id = ?";
        String sqlHotelOld  = "SELECT balance_euro FROM hotel WHERE id = 1";
        String sqlGast      = "UPDATE guests SET balance_euro = balance_euro - ? WHERE guest_id = ?";
        String sqlHotel     = "UPDATE hotel SET balance_euro = balance_euro + ? WHERE id = 1";

        double gastAlt = 0, hotelAlt = 0;

        try {
            /*Transaktion hat mehrere Schritte,musst du Auto-Commit ausschalten – sonst würde z. B.
            das Abbuchen festgeschrieben, auch wenn das Gutschreiben danach fehlschlägt.Standardmäßig macht JDBC nach
            jedem executeUpdate() sofort ein implizites COMMIT („Auto-Commit = true“).*/
            conn.setAutoCommit(false);

            // 1. alte Werte abfragen
            try (PreparedStatement ps = conn.prepareStatement(sqlGastOld)) {
                ps.setInt(1, guestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) gastAlt = rs.getDouble(1);
                    else throw new SQLException("Gast nicht gefunden!");
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlHotelOld);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) hotelAlt = rs.getDouble(1);
                else throw new SQLException("Hotel nicht gefunden!");
            }

            // 2. Updates durchführen
            try (PreparedStatement ps = conn.prepareStatement(sqlGast)) {
                ps.setDouble(1, betrag);
                ps.setInt(2, guestId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlHotel)) {
                ps.setDouble(1, betrag);
                ps.executeUpdate();
            }

            conn.commit();

            // 3. neue Werte abfragen
            double gastNeu = 0, hotelNeu = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlGastOld)) {
                ps.setInt(1, guestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) gastNeu = rs.getDouble(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlHotelOld);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) hotelNeu = rs.getDouble(1);
            }

            System.out.printf(
                    Color.GREEN_BRIGHT +
                            "Zahlung erfolgreich!" + Color.RESET+"\nGast: %.2f € → %.2f €\nHotel: %.2f € → %.2f €%n",
                    gastAlt, gastNeu, hotelAlt, hotelNeu
            );

            return true;

        } catch (SQLException e) {
            try {
                conn.rollback();
                System.out.println(Color.RED_BRIGHT +
                        "Fehler, Transaktion zurückgerollt: " + e.getMessage() +
                        Color.RESET);
            } catch (SQLException ex) {
                System.out.println("Rollback-Fehler: " + ex.getMessage());
            }
            return false;

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Fehler bei AutoCommit zurücksetzen: " + e.getMessage());
            }
        }
    }

    // ------- Hilfsmethode für Guest ---------
    public Guest getGuestById(int guestId) throws SQLException {
        String sql = "SELECT guest_id, name, lastname, email, balance_euro FROM guests WHERE guest_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Guest(
                            rs.getInt("guest_id"),
                            rs.getString("name"),
                            rs.getString("lastname"),
                            rs.getString("email"),
                            rs.getDouble("balance_euro")
                    );
                }
                return null;
            }
        }
    }

    // --------Hilfsmethode für Room ----------
    private Room getRoomById(int roomId) throws SQLException {
        String sql = "SELECT room_id, room_number, category, description, capacity, price_per_night FROM rooms WHERE room_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Room(
                            rs.getInt("room_id"),
                            rs.getString("room_number"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getInt("capacity"),
                            rs.getDouble("price_per_night")
                    );
                }
                return null;
            }
        }

    }

}

