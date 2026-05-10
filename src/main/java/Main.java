import model.Order;
import model.OrderType;
import service.OrderBookService;
import service.PerformanceService;
import service.ReportService;
import util.InputHelper;

import java.util.Optional;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);
        OrderBookService orderBookService = new OrderBookService();
        ReportService reportService = new ReportService(orderBookService);
        PerformanceService performanceService = new PerformanceService();

        System.out.println("Stock Exchange Order Book System");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choose an option: ");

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
                    System.out.println("Sample data loaded.");
                }
                case 11 -> reportService.showMarketSummary();
                case 12 -> reportService.showUserTradeGraph();
                case 0 -> {
                    running = false;
                    System.out.println("Goodbye.");
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1 - Add Buy Order");
        System.out.println("2 - Add Sell Order");
        System.out.println("3 - Display Order Book");
        System.out.println("4 - Search Order by ID");
        System.out.println("5 - Cancel Order");
        System.out.println("6 - Show Trade History");
        System.out.println("7 - Show Best Bid / Best Ask");
        System.out.println("8 - Show Price Level Summary");
        System.out.println("9 - Run Performance Test");
        System.out.println("10 - Load Sample Data");
        System.out.println("11 - Show Market Summary");
        System.out.println("12 - Show User Trade Graph");
        System.out.println("0 - Exit");
    }

    private static void addOrder(InputHelper input, OrderBookService service, OrderType type) {
        String username = input.readNonBlankString("Username: ");
        String symbol = input.readNonBlankString("Stock symbol: ").toUpperCase();
        double price = input.readPositiveDouble("Limit price: ");
        int quantity = input.readPositiveInt("Quantity: ");
        Order order = service.addOrder(username, symbol, type, price, quantity);
        System.out.println("Order submitted: " + order);
    }

    private static void searchOrder(InputHelper input, OrderBookService service) {
        int orderId = input.readInt("Order ID: ");
        Optional<Order> order = service.searchOrderById(orderId);
        System.out.println(order.map(Object::toString).orElse("Order not found."));
    }

    private static void cancelOrder(InputHelper input, OrderBookService service) {
        int orderId = input.readInt("Order ID to cancel: ");
        if (service.cancelOrder(orderId)) {
            System.out.println("Order cancelled.");
        } else {
            System.out.println("Order could not be cancelled. It may not exist or may already be closed.");
        }
    }
}
