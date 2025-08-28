public class Hotel {
    private int id;
    private String name;
    private double balanceEuro;  // Kasse des Hotels

    public Hotel(int id, String name, double balanceEuro) {
        this.id = id;
        this.name = name;
        this.balanceEuro = balanceEuro;
    }

    // Getter und Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBalanceEuro() {
        return balanceEuro;
    }

    public void setBalanceEuro(double balanceEuro) {
        this.balanceEuro = balanceEuro;
    }

    // Guthaben verändern
    public void addBalance(double amount) {
        this.balanceEuro += amount;
    }

    public void subtractBalance(double amount) {
        this.balanceEuro -= amount;
    }

    // Für die Konsolenausgabe
    public static String header() {
        return String.format("%-3s | %-20s | %-10s", "ID", "Hotelname", "Balance");
    }

    @Override
    public String toString() {
        return String.format("%-3d | %-20s | %10.2f €", id, name, balanceEuro);
    }
}