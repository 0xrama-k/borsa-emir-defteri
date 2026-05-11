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
        System.out.println("En \u0130yi Al\u0131\u015f / Sat\u0131\u015f");
        System.out.println("En \u0130yi Al\u0131\u015f: " + bestBid.map(this::formatOrder).orElse("Yok"));
        System.out.println("En \u0130yi Sat\u0131\u015f: " + bestAsk.map(this::formatOrder).orElse("Yok"));

        if (bestBid.isPresent() && bestAsk.isPresent()) {
            double spread = bestAsk.get().getPrice() - bestBid.get().getPrice();
            System.out.printf("Fark: %.2f%n", spread);
        } else {
            System.out.println("Fark: Hesaplanam\u0131yor");
        }
    }

    public void showPriceLevels() {
        System.out.println();
        System.out.println("Al\u0131\u015f Fiyat Seviyeleri");
        printLevels(orderBookService.getBuyPriceLevels(), true);
        System.out.println();
        System.out.println("Sat\u0131\u015f Fiyat Seviyeleri");
        printLevels(orderBookService.getSellPriceLevels(), false);
    }

    public void showMarketSummary() {
        int totalVolume = orderBookService.getTradeHistory().stream()
                .mapToInt(Trade::getQuantity)
                .sum();

        System.out.println();
        System.out.println("Piyasa \u00d6zeti");
        System.out.println("Toplam i\u015flem hacmi: " + totalVolume);
        System.out.println("Benzersiz kullan\u0131c\u0131lar: " + orderBookService.getUsers());
        System.out.println("Benzersiz hisse sembolleri: " + orderBookService.getSymbols());
    }

    public void showUserTradeGraph() {
        System.out.println();
        System.out.println("Kullan\u0131c\u0131 \u0130\u015flem Graf\u0131");
        if (orderBookService.getUserTradeGraph().isEmpty()) {
            System.out.println("Hen\u00fcz kullan\u0131c\u0131 i\u015flem ili\u015fkisi yok.");
            return;
        }

        for (Map.Entry<String, Map<String, Integer>> userEntry : orderBookService.getUserTradeGraph().entrySet()) {
            System.out.print(userEntry.getKey() + " -> ");
            boolean first = true;
            for (Map.Entry<String, Integer> edge : userEntry.getValue().entrySet()) {
                if (!first) {
                    System.out.print(", ");
                }
                System.out.print(edge.getKey() + " (" + edge.getValue() + " adet)");
                first = false;
            }
            System.out.println();
        }
    }

    private void printLevels(Map<String, TreeMap<Double, Integer>> levels, boolean descending) {
        if (levels.isEmpty()) {
            System.out.println("Aktif seviye yok.");
            return;
        }

        for (Map.Entry<String, TreeMap<Double, Integer>> symbolEntry : levels.entrySet()) {
            System.out.println(symbolEntry.getKey() + ":");
            Map<Double, Integer> prices = descending
                    ? symbolEntry.getValue().descendingMap()
                    : symbolEntry.getValue();
            for (Map.Entry<Double, Integer> priceEntry : prices.entrySet()) {
                System.out.printf("  Fiyat %.2f -> Miktar %d%n", priceEntry.getKey(), priceEntry.getValue());
            }
        }
    }

    private String formatOrder(Order order) {
        return String.format("%s %.2f x %d / %s",
                order.getSymbol(), order.getPrice(), order.getQuantity(), order.getUsername());
    }
}
