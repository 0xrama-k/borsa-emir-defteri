package service;

import model.Order;
import model.OrderStatus;
import model.OrderType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

public class PerformanceService {
    private static final int[] DATASET_SIZES = {100, 1000, 10000};
    private static final String[] SYMBOLS = {"ABC", "XYZ", "THY", "GARAN", "ASELS"};
    private static final String[] USERS = {"Ali", "Ayse", "Mehmet", "Zeynep", "Can", "Ece"};

    public void runPerformanceTest() {
        System.out.println();
        System.out.println("Performans Testi");
        System.out.printf("%-10s %-18s %-18s %-18s %-18s%n",
                "Emir", "Basit Ekle(ns)", "H\u0131zl\u0131 Ekle(ns)", "Basit Ara(ns)", "H\u0131zl\u0131 Ara(ns)");

        for (int size : DATASET_SIZES) {
            List<Order> sampleOrders = generateOrders(size);

            long naiveAdd = measureNaiveAdd(sampleOrders);
            long fastAdd = measureFastAdd(sampleOrders);
            long naiveSearch = measureNaiveSearch(sampleOrders);
            long fastSearch = measureFastSearch(sampleOrders);

            System.out.printf("%-10d %-18d %-18d %-18d %-18d%n",
                    size, naiveAdd, fastAdd, naiveSearch, fastSearch);
        }

        System.out.println();
        System.out.println("Big-O notu: ArrayList arama/iptal O(n), HashMap eri\u015fimi ortalama O(1),");
        System.out.println("PriorityQueue en iyi emir eri\u015fimi O(1), PriorityQueue ekleme ise O(log n).");
    }

    private List<Order> generateOrders(int size) {
        Random random = new Random(42 + size);
        ArrayList<Order> orders = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            String user = USERS[random.nextInt(USERS.length)];
            String symbol = SYMBOLS[random.nextInt(SYMBOLS.length)];
            OrderType type = random.nextBoolean() ? OrderType.BUY : OrderType.SELL;
            double price = 50 + random.nextInt(100) + random.nextDouble();
            int quantity = 1 + random.nextInt(100);
            orders.add(new Order(i, user, symbol, type, price, quantity, i));
        }
        return orders;
    }

    private long measureNaiveAdd(List<Order> orders) {
        ArrayList<Order> naiveOrders = new ArrayList<>();
        long start = System.nanoTime();
        for (Order order : orders) {
            naiveOrders.add(order);
            findNaiveBestOrder(naiveOrders, order.getType());
        }
        return System.nanoTime() - start;
    }

    private long measureFastAdd(List<Order> orders) {
        PriorityQueue<Order> buys = new PriorityQueue<>(
                Comparator.comparingDouble(Order::getPrice).reversed()
                        .thenComparingLong(Order::getSequenceNumber)
        );
        PriorityQueue<Order> sells = new PriorityQueue<>(
                Comparator.comparingDouble(Order::getPrice)
                        .thenComparingLong(Order::getSequenceNumber)
        );
        long start = System.nanoTime();
        for (Order order : orders) {
            if (order.getType() == OrderType.BUY) {
                buys.add(order);
                buys.peek();
            } else {
                sells.add(order);
                sells.peek();
            }
        }
        return System.nanoTime() - start;
    }

    private long measureNaiveSearch(List<Order> orders) {
        int targetId = orders.get(orders.size() / 2).getId();
        long start = System.nanoTime();
        for (Order order : orders) {
            if (order.getId() == targetId) {
                break;
            }
        }
        return System.nanoTime() - start;
    }

    private long measureFastSearch(List<Order> orders) {
        HashMap<Integer, Order> map = new HashMap<>();
        for (Order order : orders) {
            map.put(order.getId(), order);
        }
        int targetId = orders.get(orders.size() / 2).getId();
        long start = System.nanoTime();
        map.get(targetId);
        return System.nanoTime() - start;
    }

    private Order findNaiveBestOrder(List<Order> orders, OrderType type) {
        Order best = null;
        for (Order order : orders) {
            if (order.getType() != type || order.getStatus() == OrderStatus.CANCELLED) {
                continue;
            }
            if (best == null) {
                best = order;
            } else if (type == OrderType.BUY && order.getPrice() > best.getPrice()) {
                best = order;
            } else if (type == OrderType.SELL && order.getPrice() < best.getPrice()) {
                best = order;
            }
        }
        return best;
    }
}
