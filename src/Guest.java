public class Guest {

        private int guestId;
        private String name;
        private String lastname;
        private String email;
        private double balanceEuro;

    public Guest(int guestId, String name, String lastname, String email, double balanceEuro) {
        this.guestId = guestId;
        this.name = name;
        this.lastname = lastname;
        this.email = email;
        this.balanceEuro = balanceEuro;
    }

    public int getGuestId() {
        return guestId;
    }

    public void setGuestId(int guestId) {
        this.guestId = guestId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getBalanceEuro() {
        return balanceEuro;
    }

    public void setBalanceEuro(double balanceEuro) {
        this.balanceEuro = balanceEuro;
    }


    // Statische Kopfzeile einmalig
    public static String header() {
        return String.format("%-3s   %-15s   %-15s   %-25s     %s",
                "ID", "Name", "Familienname", "Email", "Guthaben");
    }
    @Override
    public String toString() {
        return String.format("%-3d   %-15s   %-15s   %-25s   %8.2f €",
                guestId, name, lastname, email, balanceEuro);
    }

   }
