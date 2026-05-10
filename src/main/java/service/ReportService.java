package service;

import model.Order;
import model.Trade;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class ReportService {
    private final OrderBookService orderBookService;

    public ReportService(OrderBookService orderBookService) {
        this.orderBookService = orderBookService;
    }

    public void showBestBidAsk() {
        Optional<Order> bestBid = orderBookService.getBestBid();
        Optional<Order> bestAsk = orderBookService.getBestAsk();

        System.out.println();
        System.out.println("Best Bid / Ask");
        System.out.println("Best Bid: " + bestBid.map(this::formatOrder).orElse("None"));
        System.out.println("Best Ask: " + bestAsk.map(this::formatOrder).orElse("None"));

        if (bestBid.isPresent() && bestAsk.isPresent()) {
            double spread = bestAsk.get().getPrice() - bestBid.get().getPrice();
            System.out.printf("Spread: %.2f%n", spread);
        } else {
            System.out.println("Spread: Not available");
        }
    }

    public void showPriceLevels() {
        System.out.println();
        System.out.println("Buy Price Levels");
        printLevels(orderBookService.getBuyPriceLevels(), true);
        System.out.println();
        System.out.println("Sell Price Levels");
        printLevels(orderBookService.getSellPriceLevels(), false);
    }

    public void showMarketSummary() {
        int totalVolume = orderBookService.getTradeHistory().stream()
                .mapToInt(Trade::getQuantity)
                .sum();

        System.out.println();
        System.out.println("Market Summary");
        System.out.println("Total traded volume: " + totalVolume);
        System.out.println("Unique users: " + orderBookService.getUsers());
        System.out.println("Unique stock symbols: " + orderBookService.getSymbols());
    }

    public void showUserTradeGraph() {
        System.out.println();
        System.out.println("User Trade Graph");
        if (orderBookService.getUserTradeGraph().isEmpty()) {
            System.out.println("No user trade relations yet.");
            return;
        }

        for (Map.Entry<String, Map<String, Integer>> userEntry : orderBookService.getUserTradeGraph().entrySet()) {
            System.out.print(userEntry.getKey() + " -> ");
            boolean first = true;
            for (Map.Entry<String, Integer> edge : userEntry.getValue().entrySet()) {
                if (!first) {
                    System.out.print(", ");
                }
                System.out.print(edge.getKey() + " (" + edge.getValue() + " shares)");
                first = false;
            }
            System.out.println();
        }
    }

    private void printLevels(Map<String, TreeMap<Double, Integer>> levels, boolean descending) {
        if (levels.isEmpty()) {
            System.out.println("No active levels.");
            return;
        }

        for (Map.Entry<String, TreeMap<Double, Integer>> symbolEntry : levels.entrySet()) {
            System.out.println(symbolEntry.getKey() + ":");
            Map<Double, Integer> prices = descending
                    ? symbolEntry.getValue().descendingMap()
                    : symbolEntry.getValue();
            for (Map.Entry<Double, Integer> priceEntry : prices.entrySet()) {
                System.out.printf("  Price %.2f -> Quantity %d%n", priceEntry.getKey(), priceEntry.getValue());
            }
        }
    }

    private String formatOrder(Order order) {
        return String.format("%s %.2f x %d by %s",
                order.getSymbol(), order.getPrice(), order.getQuantity(), order.getUsername());
    }
}
