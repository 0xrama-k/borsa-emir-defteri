package model;

public enum OrderStatus {
    ACTIVE,
    PARTIALLY_FILLED,
    FILLED,
    CANCELLED;

    @Override
    public String toString() {
        return switch (this) {
            case ACTIVE -> "AKT\u0130F";
            case PARTIALLY_FILLED -> "KISMEN GER\u00c7EKLE\u015eT\u0130";
            case FILLED -> "GER\u00c7EKLE\u015eT\u0130";
            case CANCELLED -> "\u0130PTAL ED\u0130LD\u0130";
        };
    }
}
