public class Booking {
    private int bookingId;
    private Guest guest;   // ganze Guest-Klasse, nicht nur ID
    private Room room;     // ganze Room-Klasse
    private String fromDate;
    private String toDate;
    private boolean pets;

    public Booking(int bookingId, Guest guest, Room room, String fromDate, String toDate, boolean pets) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.room = room;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.pets = pets;
    }

    public static String header() {
        return String.format("%-8s  %-20s   %-6s   %-12s   %-12s   %-10s   %-15s   %-8s   %-10s",
                "BookingID", "Gast", "Zimmer", "Von", "Bis", "Haustiere", "Kategorie", "Plätze", "Preis");
    }

    @Override
    public String toString() {
        return String.format("%-8d   %-20s   %-6s   %-12s   %-12s   %-10s   %-15s   %-9s  %.2f €",
                bookingId,
                guest.getName() + " " + guest.getLastname(),
                room.getRoomNumber(),
                fromDate,
                toDate,
                pets ? "Ja" : "Nein",
                room.getCategory(),
                room.getCapacity(),
                room.getPricePerNight()
        );
    }
}
