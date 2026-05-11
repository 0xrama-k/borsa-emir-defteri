package model;

public enum OrderType {
    BUY,
    SELL;

    @Override
    public String toString() {
        return switch (this) {
            case BUY -> "ALI\u015e";
            case SELL -> "SATI\u015e";
        };
    }
}
