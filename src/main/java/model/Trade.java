package model;

import java.time.LocalDateTime;

public class Trade {
    private final int tradeId;
    private final int buyOrderId;
    private final int sellOrderId;
    private final String buyerUsername;
    private final String sellerUsername;
    private final String symbol;
    private final double price;
    private final int quantity;
    private final LocalDateTime timestamp;

    public Trade(
            int tradeId,
            int buyOrderId,
            int sellOrderId,
            String buyerUsername,
            String sellerUsername,
            String symbol,
            double price,
            int quantity
    ) {
        this.tradeId = tradeId;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.buyerUsername = buyerUsername;
        this.sellerUsername = sellerUsername;
        this.symbol = symbol;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = LocalDateTime.now();
    }

    public int getTradeId() {
        return tradeId;
    }

    public int getBuyOrderId() {
        return buyOrderId;
    }

    public int getSellOrderId() {
        return sellOrderId;
    }

    public String getBuyerUsername() {
        return buyerUsername;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "\u0130\u015flem #"
                + tradeId
                + " | "
                + symbol
                + " | Fiyat: "
                + String.format("%.2f", price)
                + " | Miktar: "
                + quantity
                + " | Al\u0131c\u0131: "
                + buyerUsername
                + " | Sat\u0131c\u0131: "
                + sellerUsername
                + " | Al\u0131\u015fEmri: "
                + buyOrderId
                + " | Sat\u0131\u015fEmri: "
                + sellOrderId
                + " | "
                + timestamp;
    }
}
