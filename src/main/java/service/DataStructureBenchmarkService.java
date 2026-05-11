package service;

import model.Order;
import model.OrderStatus;
import model.OrderType;
import util.BenchmarkResult;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.TreeMap;

public class DataStructureBenchmarkService {
    private static final int[] DATASET_SIZES = {100, 1000, 10000};
    private static final int REPEATS = 8;
    private static final String[] SYMBOLS = {"ABC", "XYZ", "THY", "ASELS", "GARAN"};
    private static final String[] USERS = {"Ali", "Ayse", "Mehmet", "Zeynep", "Can"};

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        DataStructureBenchmarkService benchmarkService = new DataStructureBenchmarkService();
        List<BenchmarkResult> results = benchmarkService.runBenchmarks();
        benchmarkService.printMarkdownTables(results);
    }

    public List<BenchmarkResult> runBenchmarks() {
        List<BenchmarkResult> results = new ArrayList<>();
        for (int size : DATASET_SIZES) {
            results.add(runAddBenchmark(size));
            results.add(runSearchBenchmark(size));
            results.add(runCancelBenchmark(size));
            results.add(runBestOrderBenchmark(size));
            results.add(runPriceLevelBenchmark(size));
        }
        return results;
    }

    private BenchmarkResult runAddBenchmark(int size) {
        long optimizedTotal = 0;
        long naiveTotal = 0;
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            List<SampleOrder> sampleOrders = generateSampleOrders(size, repeat);

            long optimizedStart = System.nanoTime();
            withMutedOutput(() -> {
                OrderBookService service = new OrderBookService();
                for (SampleOrder sampleOrder : sampleOrders) {
                    service.addOrder(sampleOrder.username(), sampleOrder.symbol(), sampleOrder.type(), sampleOrder.price(), sampleOrder.quantity());
                }
            });
            optimizedTotal += System.nanoTime() - optimizedStart;

            long naiveStart = System.nanoTime();
            NaiveOrderBook naiveOrderBook = new NaiveOrderBook();
            for (int i = 0; i < sampleOrders.size(); i++) {
                SampleOrder sampleOrder = sampleOrders.get(i);
                naiveOrderBook.add(toOrder(i + 1, sampleOrder));
            }
            naiveTotal += System.nanoTime() - naiveStart;
        }
        return averageResult(size, "Emir ekleme", optimizedTotal, naiveTotal);
    }

    private BenchmarkResult runSearchBenchmark(int size) {
        long optimizedTotal = 0;
        long naiveTotal = 0;
        int targetId = size / 2;
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            PreparedBooks books = prepareBooks(size, repeat);

            long optimizedStart = System.nanoTime();
            books.optimized().searchOrderById(targetId);
            optimizedTotal += System.nanoTime() - optimizedStart;

            long naiveStart = System.nanoTime();
            books.naive().search(targetId);
            naiveTotal += System.nanoTime() - naiveStart;
        }
        return averageResult(size, "ID ile emir arama", optimizedTotal, naiveTotal);
    }

    private BenchmarkResult runCancelBenchmark(int size) {
        long optimizedTotal = 0;
        long naiveTotal = 0;
        int targetId = size / 2;
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            PreparedBooks books = prepareBooks(size, repeat);

            long optimizedStart = System.nanoTime();
            books.optimized().cancelOrder(targetId);
            optimizedTotal += System.nanoTime() - optimizedStart;

            long naiveStart = System.nanoTime();
            books.naive().cancel(targetId);
            naiveTotal += System.nanoTime() - naiveStart;
        }
        return averageResult(size, "Emir iptali", optimizedTotal, naiveTotal);
    }

    private BenchmarkResult runBestOrderBenchmark(int size) {
        long optimizedTotal = 0;
        long naiveTotal = 0;
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            PreparedBooks books = prepareBooks(size, repeat);

            // PriorityQueue en iyi emri k\u00f6kte tuttu\u011fu i\u00e7in peek benzeri eri\u015fim sabit zamana yak\u0131nd\u0131r.
            long optimizedStart = System.nanoTime();
            books.optimized().getBestBid();
            books.optimized().getBestAsk();
            optimizedTotal += System.nanoTime() - optimizedStart;

            // ArrayList en iyi al\u0131\u015f ve sat\u0131\u015f fiyat\u0131n\u0131 bulmak i\u00e7in t\u00fcm emirleri tarar.
            long naiveStart = System.nanoTime();
            books.naive().bestBuy();
            books.naive().bestSell();
            naiveTotal += System.nanoTime() - naiveStart;
        }
        return averageResult(size, "En iyi al\u0131\u015f / sat\u0131\u015f eri\u015fimi", optimizedTotal, naiveTotal);
    }

    private BenchmarkResult runPriceLevelBenchmark(int size) {
        long optimizedTotal = 0;
        long naiveTotal = 0;
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            PreparedBooks books = prepareBooks(size, repeat);

            // TreeMap fiyat seviyelerini ekleme s\u0131ras\u0131nda g\u00fcncel ve s\u0131ral\u0131 tutar.
            long optimizedStart = System.nanoTime();
            books.optimized().getBuyPriceLevels();
            books.optimized().getSellPriceLevels();
            optimizedTotal += System.nanoTime() - optimizedStart;

            // Basit yakla\u015f\u0131m fiyatlar\u0131 sonradan gruplar ve manuel olarak s\u0131ralar.
            long naiveStart = System.nanoTime();
            books.naive().priceLevels(OrderType.BUY);
            books.naive().priceLevels(OrderType.SELL);
            naiveTotal += System.nanoTime() - naiveStart;
        }
        return averageResult(size, "Fiyat seviyesi \u00f6zeti", optimizedTotal, naiveTotal);
    }

    private PreparedBooks prepareBooks(int size, int repeat) {
        List<SampleOrder> sampleOrders = generateSampleOrders(size, repeat);
        OrderBookService optimized = new OrderBookService();
        NaiveOrderBook naive = new NaiveOrderBook();

        withMutedOutput(() -> {
            for (int i = 0; i < sampleOrders.size(); i++) {
                SampleOrder sampleOrder = sampleOrders.get(i);
                optimized.addOrder(sampleOrder.username(), sampleOrder.symbol(), sampleOrder.type(), sampleOrder.price(), sampleOrder.quantity());
                naive.add(toOrder(i + 1, sampleOrder));
            }
        });

        return new PreparedBooks(optimized, naive);
    }

    private List<SampleOrder> generateSampleOrders(int size, int repeat) {
        Random random = new Random(42L + size + repeat);
        ArrayList<SampleOrder> orders = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            OrderType type = random.nextBoolean() ? OrderType.BUY : OrderType.SELL;
            double price = type == OrderType.BUY
                    ? 80 + random.nextInt(15) + random.nextDouble()
                    : 105 + random.nextInt(15) + random.nextDouble();
            orders.add(new SampleOrder(
                    USERS[random.nextInt(USERS.length)],
                    SYMBOLS[random.nextInt(SYMBOLS.length)],
                    type,
                    price,
                    1 + random.nextInt(100)
            ));
        }
        return orders;
    }

    private Order toOrder(int id, SampleOrder sampleOrder) {
        return new Order(id, sampleOrder.username(), sampleOrder.symbol(), sampleOrder.type(),
                sampleOrder.price(), sampleOrder.quantity(), id);
    }

    private BenchmarkResult averageResult(int size, String operation, long optimizedTotal, long naiveTotal) {
        return new BenchmarkResult(size, operation, optimizedTotal / REPEATS, naiveTotal / REPEATS);
    }

    private void withMutedOutput(Runnable runnable) {
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            runnable.run();
        } finally {
            System.setOut(originalOut);
        }
    }

    private void printMarkdownTables(List<BenchmarkResult> results) {
        for (int size : DATASET_SIZES) {
            System.out.println("### " + size + " Emir");
            System.out.println();
            System.out.println("| \u0130\u015flem | \u0130yile\u015ftirilmi\u015f Ortalama (ns) | Basit Ortalama (ns) |");
            System.out.println("|---|---:|---:|");
            for (BenchmarkResult result : results) {
                if (result.getDatasetSize() == size) {
                    System.out.printf("| %s | %d | %d |%n",
                            result.getOperation(),
                            result.getOptimizedAverageNs(),
                            result.getNaiveAverageNs());
                }
            }
            System.out.println();
        }
    }

    private record SampleOrder(String username, String symbol, OrderType type, double price, int quantity) {
    }

    private record PreparedBooks(OrderBookService optimized, NaiveOrderBook naive) {
    }

    private static class NaiveOrderBook {
        private final ArrayList<Order> orders = new ArrayList<>();

        void add(Order order) {
            orders.add(order);
        }

        Order search(int orderId) {
            for (Order order : orders) {
                if (order.getId() == orderId) {
                    return order;
                }
            }
            return null;
        }

        boolean cancel(int orderId) {
            Order order = search(orderId);
            if (order == null || !order.isOpen()) {
                return false;
            }
            order.setStatus(OrderStatus.CANCELLED);
            return true;
        }

        Order bestBuy() {
            return orders.stream()
                    .filter(Order::isOpen)
                    .filter(order -> order.getType() == OrderType.BUY)
                    .max(Comparator.comparingDouble(Order::getPrice)
                            .thenComparing(order -> -order.getSequenceNumber()))
                    .orElse(null);
        }

        Order bestSell() {
            return orders.stream()
                    .filter(Order::isOpen)
                    .filter(order -> order.getType() == OrderType.SELL)
                    .min(Comparator.comparingDouble(Order::getPrice)
                            .thenComparingLong(Order::getSequenceNumber))
                    .orElse(null);
        }

        TreeMap<Double, Integer> priceLevels(OrderType type) {
            HashMap<Double, Integer> grouped = new HashMap<>();
            for (Order order : orders) {
                if (order.isOpen() && order.getType() == type) {
                    grouped.merge(order.getPrice(), order.getQuantity(), Integer::sum);
                }
            }
            return new TreeMap<>(grouped);
        }
    }
}
