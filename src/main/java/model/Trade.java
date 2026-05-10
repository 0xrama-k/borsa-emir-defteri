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
        return "Trade #"
                + tradeId
                + " | "
                + symbol
                + " | Price: "
                + String.format("%.2f", price)
                + " | Quantity: "
                + quantity
                + " | Buyer: "
                + buyerUsername
                + " | Seller: "
                + sellerUsername
                + " | BuyOrder: "
                + buyOrderId
                + " | SellOrder: "
                + sellOrderId
                + " | "
                + timestamp;
    }
}
