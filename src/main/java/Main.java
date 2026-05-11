import model.Order;
import model.OrderType;
import service.OrderBookService;
import service.PerformanceService;
import service.ReportService;
import util.InputHelper;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);
        OrderBookService orderBookService = new OrderBookService();
        ReportService reportService = new ReportService(orderBookService);
        PerformanceService performanceService = new PerformanceService();

        System.out.println("Borsa Emir Defteri Sistemi");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Se\u00e7iminiz: ");

            switch (choice) {
                case 1 -> addOrder(input, orderBookService, OrderType.BUY);
                case 2 -> addOrder(input, orderBookService, OrderType.SELL);
                case 3 -> orderBookService.displayOrderBook();
                case 4 -> searchOrder(input, orderBookService);
                case 5 -> cancelOrder(input, orderBookService);
                case 6 -> orderBookService.displayTradeHistory();
                case 7 -> reportService.showBestBidAsk();
                case 8 -> reportService.showPriceLevels();
                case 9 -> performanceService.runPerformanceTest();
                case 10 -> {
                    orderBookService.loadSampleData();
                    System.out.println("\u00d6rnek veriler y\u00fcklendi.");
                }
                case 11 -> reportService.showMarketSummary();
                case 12 -> reportService.showUserTradeGraph();
                case 0 -> {
                    running = false;
                    System.out.println("G\u00fcle g\u00fcle.");
                }
                default -> System.out.println("Ge\u00e7ersiz se\u00e7enek.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1 - Al\u0131\u015f Emri Ekle");
        System.out.println("2 - Sat\u0131\u015f Emri Ekle");
        System.out.println("3 - Emir Defterini G\u00f6ster");
        System.out.println("4 - ID ile Emir Ara");
        System.out.println("5 - Emir \u0130ptal Et");
        System.out.println("6 - \u0130\u015flem Ge\u00e7mi\u015fini G\u00f6ster");
        System.out.println("7 - En \u0130yi Al\u0131\u015f / En \u0130yi Sat\u0131\u015f");
        System.out.println("8 - Fiyat Seviyesi \u00d6zetini G\u00f6ster");
        System.out.println("9 - Performans Testini \u00c7al\u0131\u015ft\u0131r");
        System.out.println("10 - \u00d6rnek Verileri Y\u00fckle");
        System.out.println("11 - Piyasa \u00d6zetini G\u00f6ster");
        System.out.println("12 - Kullan\u0131c\u0131 \u0130\u015flem Graf\u0131n\u0131 G\u00f6ster");
        System.out.println("0 - \u00c7\u0131k\u0131\u015f");
    }

    private static void addOrder(InputHelper input, OrderBookService service, OrderType type) {
        String username = input.readNonBlankString("Kullan\u0131c\u0131 ad\u0131: ");
        String symbol = input.readNonBlankString("Hisse sembol\u00fc: ").toUpperCase();
        double price = input.readPositiveDouble("Limit fiyat\u0131: ");
        int quantity = input.readPositiveInt("Miktar: ");
        Order order = service.addOrder(username, symbol, type, price, quantity);
        System.out.println("Emir g\u00f6nderildi: " + order);
    }

    private static void searchOrder(InputHelper input, OrderBookService service) {
        int orderId = input.readInt("Emir ID: ");
        Optional<Order> order = service.searchOrderById(orderId);
        System.out.println(order.map(Object::toString).orElse("Emir bulunamad\u0131."));
    }

    private static void cancelOrder(InputHelper input, OrderBookService service) {
        int orderId = input.readInt("\u0130ptal edilecek emir ID: ");
        if (service.cancelOrder(orderId)) {
            System.out.println("Emir iptal edildi.");
        } else {
            System.out.println("Emir iptal edilemedi. Emir bulunmuyor veya zaten kapanm\u0131\u015f olabilir.");
        }
    }
}
