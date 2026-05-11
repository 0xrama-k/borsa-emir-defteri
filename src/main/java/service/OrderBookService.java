package service;

import model.Action;
import model.Order;
import model.OrderStatus;
import model.OrderType;
import model.Trade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Stack;
import java.util.TreeMap;

public class OrderBookService {
    private final PriorityQueue<Order> buyOrders;
    private final PriorityQueue<Order> sellOrders;
    private final HashMap<Integer, Order> orderMap;
    private final LinkedList<Trade> tradeHistory;
    private final Stack<Action> actionHistory;
    private final Set<String> symbols;
    private final Set<String> users;
    private final Map<String, TreeMap<Double, Integer>> buyPriceLevels;
    private final Map<String, TreeMap<Double, Integer>> sellPriceLevels;
    private final Map<String, Map<String, Integer>> userTradeGraph;
    private int nextOrderId;
    private int nextTradeId;
    private long nextSequenceNumber;

    public OrderBookService() {
        buyOrders = new PriorityQueue<>(
                Comparator.comparingDouble(Order::getPrice).reversed()
                        .thenComparingLong(Order::getSequenceNumber)
        );
        sellOrders = new PriorityQueue<>(
                Comparator.comparingDouble(Order::getPrice)
                        .thenComparingLong(Order::getSequenceNumber)
        );
        orderMap = new HashMap<>();
        tradeHistory = new LinkedList<>();
        actionHistory = new Stack<>();
        symbols = new HashSet<>();
        users = new HashSet<>();
        buyPriceLevels = new HashMap<>();
        sellPriceLevels = new HashMap<>();
        userTradeGraph = new LinkedHashMap<>();
        nextOrderId = 1;
        nextTradeId = 1;
        nextSequenceNumber = 1;
    }

    public Order createOrder(String username, String symbol, OrderType type, double price, int quantity) {
        return new Order(nextOrderId++, username, symbol, type, price, quantity, nextSequenceNumber++);
    }

    public Order addOrder(String username, String symbol, OrderType type, double price, int quantity) {
        Order order = createOrder(username, symbol, type, price, quantity);
        addOrder(order);
        return order;
    }

    public void addOrder(Order order) {
        symbols.add(order.getSymbol());
        users.add(order.getUsername());
        orderMap.put(order.getId(), order);

        if (order.getType() == OrderType.BUY) {
            matchBuyOrder(order);
            if (order.isOpen()) {
                buyOrders.add(order);
                addPriceLevel(buyPriceLevels, order);
            }
        } else {
            matchSellOrder(order);
            if (order.isOpen()) {
                sellOrders.add(order);
                addPriceLevel(sellPriceLevels, order);
            }
        }

        actionHistory.push(new Action("EKLE", order.getId(), order.getSymbol() + " i\u00e7in " + order.getType() + " emri eklendi"));
    }

    public Optional<Order> searchOrderById(int orderId) {
        return Optional.ofNullable(orderMap.get(orderId));
    }

    public boolean cancelOrder(int orderId) {
        Order order = orderMap.get(orderId);
        if (order == null || !order.isOpen()) {
            return false;
        }

        order.setStatus(OrderStatus.CANCELLED);
        if (order.getType() == OrderType.BUY) {
            removePriceLevel(buyPriceLevels, order);
        } else {
            removePriceLevel(sellPriceLevels, order);
        }
        actionHistory.push(new Action("\u0130PTAL", orderId, orderId + " numaral\u0131 emir iptal edildi"));
        return true;
    }

    public List<Order> getBuyOrdersSnapshot() {
        cleanTopOrders(buyOrders);
        return sortedOpenOrders(buyOrders, buyOrders.comparator());
    }

    public List<Order> getSellOrdersSnapshot() {
        cleanTopOrders(sellOrders);
        return sortedOpenOrders(sellOrders, sellOrders.comparator());
    }

    public Optional<Order> getBestBid() {
        cleanTopOrders(buyOrders);
        return Optional.ofNullable(buyOrders.peek());
    }

    public Optional<Order> getBestAsk() {
        cleanTopOrders(sellOrders);
        return Optional.ofNullable(sellOrders.peek());
    }

    public LinkedList<Trade> getTradeHistory() {
        return tradeHistory;
    }

    public Stack<Action> getActionHistory() {
        return actionHistory;
    }

    public Set<String> getSymbols() {
        return symbols;
    }

    public Set<String> getUsers() {
        return users;
    }

    public Map<String, TreeMap<Double, Integer>> getBuyPriceLevels() {
        return buyPriceLevels;
    }

    public Map<String, TreeMap<Double, Integer>> getSellPriceLevels() {
        return sellPriceLevels;
    }

    public Map<String, Map<String, Integer>> getUserTradeGraph() {
        return userTradeGraph;
    }

    public void displayOrderBook() {
        List<Order> buys = getBuyOrdersSnapshot();
        List<Order> sells = getSellOrdersSnapshot();
        int rows = Math.max(buys.size(), sells.size());

        System.out.println();
        System.out.println("ALI\u015e EM\u0130RLER\u0130                            SATI\u015e EM\u0130RLER\u0130");
        System.out.printf("%-8s %-10s %-12s %-8s    %-8s %-10s %-12s %-8s%n",
                "Fiyat", "Miktar", "Kullan\u0131c\u0131", "Sembol", "Fiyat", "Miktar", "Kullan\u0131c\u0131", "Sembol");

        for (int i = 0; i < rows; i++) {
            String buyText = "";
            String sellText = "";
            if (i < buys.size()) {
                Order buy = buys.get(i);
                buyText = String.format("%-8.2f %-10d %-12s %-8s",
                        buy.getPrice(), buy.getQuantity(), buy.getUsername(), buy.getSymbol());
            } else {
                buyText = String.format("%-42s", "");
            }
            if (i < sells.size()) {
                Order sell = sells.get(i);
                sellText = String.format("%-8.2f %-10d %-12s %-8s",
                        sell.getPrice(), sell.getQuantity(), sell.getUsername(), sell.getSymbol());
            }
            System.out.println(buyText + "    " + sellText);
        }
        System.out.println();
    }

    public void displayTradeHistory() {
        if (tradeHistory.isEmpty()) {
            System.out.println("Hen\u00fcz ger\u00e7ekle\u015fen i\u015flem yok.");
            return;
        }
        for (Trade trade : tradeHistory) {
            System.out.println(trade);
        }
    }

    public void loadSampleData() {
        addOrder("Ali", "ABC", OrderType.BUY, 105.00, 10);
        addOrder("Mehmet", "ABC", OrderType.BUY, 103.00, 20);
        addOrder("Ayse", "ABC", OrderType.SELL, 106.00, 5);
        addOrder("Zeynep", "ABC", OrderType.SELL, 108.00, 15);
        addOrder("Can", "XYZ", OrderType.SELL, 50.00, 30);
        addOrder("Ece", "XYZ", OrderType.BUY, 52.00, 12);
    }

    private void matchBuyOrder(Order buyOrder) {
        while (buyOrder.isOpen()) {
            cleanTopOrders(sellOrders);
            Order sellOrder = findBestMatchingSell(buyOrder);
            if (sellOrder == null) {
                break;
            }
            executeTrade(buyOrder, sellOrder, sellOrder.getPrice());
            if (!sellOrder.isOpen()) {
                sellOrders.remove(sellOrder);
            }
        }
    }

    private void matchSellOrder(Order sellOrder) {
        while (sellOrder.isOpen()) {
            cleanTopOrders(buyOrders);
            Order buyOrder = findBestMatchingBuy(sellOrder);
            if (buyOrder == null) {
                break;
            }
            executeTrade(buyOrder, sellOrder, buyOrder.getPrice());
            if (!buyOrder.isOpen()) {
                buyOrders.remove(buyOrder);
            }
        }
    }

    private Order findBestMatchingSell(Order buyOrder) {
        return sellOrders.stream()
                .filter(Order::isOpen)
                .filter(order -> order.getSymbol().equals(buyOrder.getSymbol()))
                .filter(order -> buyOrder.getPrice() >= order.getPrice())
                .min(sellOrders.comparator())
                .orElse(null);
    }

    private Order findBestMatchingBuy(Order sellOrder) {
        return buyOrders.stream()
                .filter(Order::isOpen)
                .filter(order -> order.getSymbol().equals(sellOrder.getSymbol()))
                .filter(order -> order.getPrice() >= sellOrder.getPrice())
                .min(buyOrders.comparator())
                .orElse(null);
    }

    private void executeTrade(Order buyOrder, Order sellOrder, double tradePrice) {
        int matchedQuantity = Math.min(buyOrder.getQuantity(), sellOrder.getQuantity());
        removePriceLevel(buyPriceLevels, buyOrder, matchedQuantity);
        removePriceLevel(sellPriceLevels, sellOrder, matchedQuantity);

        buyOrder.reduceQuantity(matchedQuantity);
        sellOrder.reduceQuantity(matchedQuantity);

        Trade trade = new Trade(
                nextTradeId++,
                buyOrder.getId(),
                sellOrder.getId(),
                buyOrder.getUsername(),
                sellOrder.getUsername(),
                buyOrder.getSymbol(),
                tradePrice,
                matchedQuantity
        );
        tradeHistory.add(trade);
        addTradeGraphEdge(buyOrder.getUsername(), sellOrder.getUsername(), matchedQuantity);

        System.out.printf(
                "\u0130\u015eLEM GER\u00c7EKLE\u015eT\u0130: %s | Fiyat: %.2f | Miktar: %d | Al\u0131c\u0131: %s | Sat\u0131c\u0131: %s%n",
                trade.getSymbol(),
                trade.getPrice(),
                trade.getQuantity(),
                trade.getBuyerUsername(),
                trade.getSellerUsername()
        );
    }

    private void cleanTopOrders(PriorityQueue<Order> orders) {
        while (!orders.isEmpty() && !orders.peek().isOpen()) {
            orders.poll();
        }
    }

    private List<Order> sortedOpenOrders(PriorityQueue<Order> source, Comparator<? super Order> comparator) {
        ArrayList<Order> orders = new ArrayList<>();
        for (Order order : source) {
            if (order.isOpen()) {
                orders.add(order);
            }
        }
        orders.sort(comparator);
        return orders;
    }

    private void addPriceLevel(Map<String, TreeMap<Double, Integer>> levels, Order order) {
        levels.computeIfAbsent(order.getSymbol(), symbol -> new TreeMap<>())
                .merge(order.getPrice(), order.getQuantity(), Integer::sum);
    }

    private void removePriceLevel(Map<String, TreeMap<Double, Integer>> levels, Order order) {
        removePriceLevel(levels, order, order.getQuantity());
    }

    private void removePriceLevel(Map<String, TreeMap<Double, Integer>> levels, Order order, int quantity) {
        TreeMap<Double, Integer> symbolLevels = levels.get(order.getSymbol());
        if (symbolLevels == null) {
            return;
        }
        int updatedQuantity = symbolLevels.getOrDefault(order.getPrice(), 0) - quantity;
        if (updatedQuantity <= 0) {
            symbolLevels.remove(order.getPrice());
        } else {
            symbolLevels.put(order.getPrice(), updatedQuantity);
        }
        if (symbolLevels.isEmpty()) {
            levels.remove(order.getSymbol());
        }
    }

    private void addTradeGraphEdge(String buyer, String seller, int quantity) {
        userTradeGraph.computeIfAbsent(buyer, user -> new LinkedHashMap<>())
                .merge(seller, quantity, Integer::sum);
        userTradeGraph.computeIfAbsent(seller, user -> new LinkedHashMap<>())
                .merge(buyer, quantity, Integer::sum);
    }
}
