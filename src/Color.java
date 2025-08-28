public enum Color {
    RESET("\u001B[0m"),
    YELLOW_BRIGHT("\u001B[93m"), // Orange-Ersatz
    BLUE_BRIGHT("\u001B[94m"),
    GREEN_BRIGHT("\u001B[92m"),
    RED_BRIGHT("\u001B[91m"),
    PURPLE("\u001B[35m");
    private final String code;

    Color(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return code;
    }


}
