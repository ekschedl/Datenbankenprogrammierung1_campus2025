public class Room {
    private int roomId;
    private String roomNumber;
    private String category;
    private String description;
    private int capacity;
    private double pricePerNight;

    // Konstruktor
    public Room(int roomId, String roomNumber, String category, String description, int capacity, double pricePerNight) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.category = category;
        this.description = description;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
    }

    // Getter & Setter
    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    // Kopfzeile
    public static String header() {
        return String.format("%-3s   %-6s   %-15s   %-30s                      %-8s   %s",
                "ID", "Nummer", "Kategorie", "Beschreibung", "Plätze", "Preis/Nacht");
    }

    // Ausgabe pro Zeile
    @Override
    public String toString() {
        return String.format("%-3d   %-6s   %-15s   %-50s   %-8d   %8.2f €",
                roomId, roomNumber, category, description, capacity, pricePerNight);
    }
}
