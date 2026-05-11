package model;

import java.time.LocalDateTime;

public class Order {
    private final int id;
    private final String username;
    private final String symbol;
    private final OrderType type;
    private final double price;
    private int quantity;
    private final int originalQuantity;
    private final LocalDateTime timestamp;
    private final long sequenceNumber;
    private OrderStatus status;

    public Order(
            int id,
            String username,
            String symbol,
            OrderType type,
            double price,
            int quantity,
            long sequenceNumber
    ) {
        this.id = id;
        this.username = username;
        this.symbol = symbol.toUpperCase();
        this.type = type;
        this.price = price;
        this.quantity = quantity;
        this.originalQuantity = quantity;
        this.timestamp = LocalDateTime.now();
        this.sequenceNumber = sequenceNumber;
        this.status = OrderStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getSymbol() {
        return symbol;
    }

    public OrderType getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getOriginalQuantity() {
        return originalQuantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public boolean isOpen() {
        return status == OrderStatus.ACTIVE || status == OrderStatus.PARTIALLY_FILLED;
    }

    public void reduceQuantity(int executedQuantity) {
        if (executedQuantity < 0 || executedQuantity > quantity) {
            throw new IllegalArgumentException("Ger\u00e7ekle\u015fen miktar ge\u00e7ersiz.");
        }
        quantity -= executedQuantity;
        if (quantity == 0) {
            status = OrderStatus.FILLED;
        } else if (quantity < originalQuantity) {
            status = OrderStatus.PARTIALLY_FILLED;
        }
    }

    @Override
    public String toString() {
        return "Emir{"
                + "id=" + id
                + ", kullan\u0131c\u0131='" + username + '\''
                + ", sembol='" + symbol + '\''
                + ", t\u00fcr=" + type
                + ", fiyat=" + String.format("%.2f", price)
                + ", miktar=" + quantity
                + ", ilkMiktar=" + originalQuantity
                + ", durum=" + status
                + '}';
    }
}
