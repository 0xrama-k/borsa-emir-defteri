package ui;

import model.Order;
import model.OrderType;
import model.Trade;
import service.OrderBookService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class OrderBookFrame extends JFrame {
    private final OrderBookService orderBookService;
    private final DefaultTableModel buyTableModel;
    private final DefaultTableModel sellTableModel;
    private final DefaultTableModel tradeTableModel;
    private final JTextArea reportArea;
    private final JTextField usernameField;
    private final JTextField symbolField;
    private final JTextField priceField;
    private final JTextField quantityField;
    private final JTextField orderIdField;
    private final JComboBox<OrderType> orderTypeBox;

    public OrderBookFrame() {
        super("Borsa Emir Defteri Sistemi");
        orderBookService = new OrderBookService();
        buyTableModel = createOrderTableModel();
        sellTableModel = createOrderTableModel();
        tradeTableModel = createTradeTableModel();
        reportArea = new JTextArea();
        usernameField = new JTextField(12);
        symbolField = new JTextField(8);
        priceField = new JTextField(8);
        quantityField = new JTextField(8);
        orderIdField = new JTextField(8);
        orderTypeBox = new JComboBox<>(OrderType.values());

        configureFrame();
        setContentPane(buildContent());
        refreshAll();
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(buildInputPanel(), BorderLayout.NORTH);
        root.add(buildTabs(), BorderLayout.CENTER);
        root.add(buildActionPanel(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Emir Giri\u015fi"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addInput(panel, gbc, 0, "Kullan\u0131c\u0131", usernameField);
        addInput(panel, gbc, 1, "Sembol", symbolField);
        addInput(panel, gbc, 2, "T\u00fcr", orderTypeBox);
        addInput(panel, gbc, 3, "Fiyat", priceField);
        addInput(panel, gbc, 4, "Miktar", quantityField);

        JButton submitButton = new JButton("Emri G\u00f6nder");
        submitButton.addActionListener(event -> submitOrder());
        gbc.gridx = 10;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        panel.add(submitButton, gbc);
        return panel;
    }

    private void addInput(JPanel panel, GridBagConstraints gbc, int column, String label, java.awt.Component field) {
        gbc.gridheight = 1;
        gbc.gridx = column * 2;
        gbc.gridy = 0;
        panel.add(new JLabel(label, SwingConstants.RIGHT), gbc);
        gbc.gridx = column * 2 + 1;
        gbc.gridy = 0;
        panel.add(field, gbc);
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Emir Defteri", buildOrderBookPanel());
        tabs.addTab("\u0130\u015flemler", buildTradePanel());
        tabs.addTab("Raporlar", buildReportPanel());
        return tabs;
    }

    private JPanel buildOrderBookPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        JTable buyTable = createTable(buyTableModel);
        JTable sellTable = createTable(sellTableModel);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(wrapTable("Al\u0131\u015f Emirleri", buyTable), gbc);
        gbc.gridx = 1;
        panel.add(wrapTable("Sat\u0131\u015f Emirleri", sellTable), gbc);
        return panel;
    }

    private JPanel buildTradePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(wrapTable("\u0130\u015flem Ge\u00e7mi\u015fi", createTable(tradeTableModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        reportArea.setEditable(false);
        reportArea.setLineWrap(false);
        reportArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bestBidAskButton = new JButton("En \u0130yi Al\u0131\u015f / Sat\u0131\u015f");
        JButton priceLevelsButton = new JButton("Fiyat Seviyeleri");
        JButton summaryButton = new JButton("Piyasa \u00d6zeti");
        JButton graphButton = new JButton("Kullan\u0131c\u0131 Graf\u0131");

        bestBidAskButton.addActionListener(event -> showBestBidAsk());
        priceLevelsButton.addActionListener(event -> showPriceLevels());
        summaryButton.addActionListener(event -> showMarketSummary());
        graphButton.addActionListener(event -> showUserGraph());

        buttons.add(bestBidAskButton);
        buttons.add(priceLevelsButton);
        buttons.add(summaryButton);
        buttons.add(graphButton);

        panel.add(buttons, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Ara");
        JButton cancelButton = new JButton("\u0130ptal Et");
        JButton sampleButton = new JButton("\u00d6rnek Verileri Y\u00fckle");
        JButton refreshButton = new JButton("Yenile");

        searchButton.addActionListener(event -> searchOrder());
        cancelButton.addActionListener(event -> cancelOrder());
        sampleButton.addActionListener(event -> loadSampleData());
        refreshButton.addActionListener(event -> refreshAll());

        panel.add(new JLabel("Emir ID"));
        panel.add(orderIdField);
        panel.add(searchButton);
        panel.add(cancelButton);
        panel.add(sampleButton);
        panel.add(refreshButton);
        return panel;
    }

    private DefaultTableModel createOrderTableModel() {
        return new DefaultTableModel(new Object[]{"ID", "Sembol", "Kullan\u0131c\u0131", "Fiyat", "Miktar", "\u0130lk Miktar", "Durum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private DefaultTableModel createTradeTableModel() {
        return new DefaultTableModel(new Object[]{"\u0130\u015flem ID", "Sembol", "Fiyat", "Miktar", "Al\u0131c\u0131", "Sat\u0131c\u0131", "Al\u0131\u015f ID", "Sat\u0131\u015f ID", "Zaman"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private JPanel wrapTable(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void submitOrder() {
        try {
            String username = requireText(usernameField, "Kullan\u0131c\u0131 ad\u0131");
            String symbol = requireText(symbolField, "Sembol").toUpperCase();
            double price = parsePositiveDouble(priceField.getText(), "Fiyat");
            int quantity = parsePositiveInt(quantityField.getText(), "Miktar");
            OrderType type = (OrderType) orderTypeBox.getSelectedItem();

            Order order = orderBookService.addOrder(username, symbol, type, price, quantity);
            clearOrderFields();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Emir g\u00f6nderildi: " + order.getId());
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Ge\u00e7ersiz giri\u015f", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void searchOrder() {
        try {
            int orderId = parsePositiveInt(orderIdField.getText(), "Emir ID");
            Optional<Order> order = orderBookService.searchOrderById(orderId);
            JOptionPane.showMessageDialog(this, order.map(Object::toString).orElse("Emir bulunamad\u0131."));
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Ge\u00e7ersiz giri\u015f", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cancelOrder() {
        try {
            int orderId = parsePositiveInt(orderIdField.getText(), "Emir ID");
            boolean cancelled = orderBookService.cancelOrder(orderId);
            refreshAll();
            JOptionPane.showMessageDialog(this, cancelled ? "Emir iptal edildi." : "Emir iptal edilemedi.");
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Ge\u00e7ersiz giri\u015f", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadSampleData() {
        orderBookService.loadSampleData();
        refreshAll();
        JOptionPane.showMessageDialog(this, "\u00d6rnek veriler y\u00fcklendi.");
    }

    private void refreshAll() {
        refreshOrderTable(buyTableModel, orderBookService.getBuyOrdersSnapshot());
        refreshOrderTable(sellTableModel, orderBookService.getSellOrdersSnapshot());
        refreshTradeTable();
        showBestBidAsk();
    }

    private void refreshOrderTable(DefaultTableModel model, List<Order> orders) {
        model.setRowCount(0);
        for (Order order : orders) {
            model.addRow(new Object[]{
                    order.getId(),
                    order.getSymbol(),
                    order.getUsername(),
                    String.format("%.2f", order.getPrice()),
                    order.getQuantity(),
                    order.getOriginalQuantity(),
                    order.getStatus()
            });
        }
    }

    private void refreshTradeTable() {
        tradeTableModel.setRowCount(0);
        for (Trade trade : orderBookService.getTradeHistory()) {
            tradeTableModel.addRow(new Object[]{
                    trade.getTradeId(),
                    trade.getSymbol(),
                    String.format("%.2f", trade.getPrice()),
                    trade.getQuantity(),
                    trade.getBuyerUsername(),
                    trade.getSellerUsername(),
                    trade.getBuyOrderId(),
                    trade.getSellOrderId(),
                    trade.getTimestamp()
            });
        }
    }

    private void showBestBidAsk() {
        StringBuilder builder = new StringBuilder();
        Optional<Order> bestBid = orderBookService.getBestBid();
        Optional<Order> bestAsk = orderBookService.getBestAsk();
        builder.append("En \u0130yi Al\u0131\u015f / Sat\u0131\u015f\n\n");
        builder.append("En \u0130yi Al\u0131\u015f: ").append(bestBid.map(this::formatOrder).orElse("Yok")).append('\n');
        builder.append("En \u0130yi Sat\u0131\u015f: ").append(bestAsk.map(this::formatOrder).orElse("Yok")).append('\n');
        if (bestBid.isPresent() && bestAsk.isPresent()) {
            builder.append(String.format("Fark: %.2f%n", bestAsk.get().getPrice() - bestBid.get().getPrice()));
        } else {
            builder.append("Fark: Hesaplanam\u0131yor\n");
        }
        reportArea.setText(builder.toString());
    }

    private void showPriceLevels() {
        StringBuilder builder = new StringBuilder();
        builder.append("Al\u0131\u015f Fiyat Seviyeleri\n");
        appendLevels(builder, orderBookService.getBuyPriceLevels(), true);
        builder.append("\nSat\u0131\u015f Fiyat Seviyeleri\n");
        appendLevels(builder, orderBookService.getSellPriceLevels(), false);
        reportArea.setText(builder.toString());
    }

    private void showMarketSummary() {
        int volume = orderBookService.getTradeHistory().stream().mapToInt(Trade::getQuantity).sum();
        StringBuilder builder = new StringBuilder();
        builder.append("Piyasa \u00d6zeti\n\n");
        builder.append("Toplam i\u015flem hacmi: ").append(volume).append('\n');
        builder.append("Benzersiz kullan\u0131c\u0131lar: ").append(orderBookService.getUsers()).append('\n');
        builder.append("Benzersiz semboller: ").append(orderBookService.getSymbols()).append('\n');
        reportArea.setText(builder.toString());
    }

    private void showUserGraph() {
        StringBuilder builder = new StringBuilder();
        builder.append("Kullan\u0131c\u0131 \u0130\u015flem Graf\u0131\n\n");
        if (orderBookService.getUserTradeGraph().isEmpty()) {
            builder.append("Hen\u00fcz kullan\u0131c\u0131 i\u015flem ili\u015fkisi yok.\n");
        }
        for (Map.Entry<String, Map<String, Integer>> userEntry : orderBookService.getUserTradeGraph().entrySet()) {
            builder.append(userEntry.getKey()).append(" -> ");
            boolean first = true;
            for (Map.Entry<String, Integer> edge : userEntry.getValue().entrySet()) {
                if (!first) {
                    builder.append(", ");
                }
                builder.append(edge.getKey()).append(" (").append(edge.getValue()).append(" adet)");
                first = false;
            }
            builder.append('\n');
        }
        reportArea.setText(builder.toString());
    }

    private void appendLevels(StringBuilder builder, Map<String, TreeMap<Double, Integer>> levels, boolean descending) {
        if (levels.isEmpty()) {
            builder.append("Aktif seviye yok.\n");
            return;
        }
        for (Map.Entry<String, TreeMap<Double, Integer>> symbolEntry : levels.entrySet()) {
            builder.append(symbolEntry.getKey()).append(":\n");
            Map<Double, Integer> prices = descending
                    ? symbolEntry.getValue().descendingMap()
                    : symbolEntry.getValue();
            for (Map.Entry<Double, Integer> priceEntry : prices.entrySet()) {
                builder.append(String.format("  Fiyat %.2f -> Miktar %d%n", priceEntry.getKey(), priceEntry.getValue()));
            }
        }
    }

    private String formatOrder(Order order) {
        return String.format("%s %.2f x %d by %s",
                order.getSymbol(), order.getPrice(), order.getQuantity(), order.getUsername());
    }

    private void clearOrderFields() {
        usernameField.setText("");
        symbolField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    private String requireText(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + " bo\u015f olamaz.");
        }
        return value;
    }

    private double parsePositiveDouble(String value, String label) {
        try {
            double number = Double.parseDouble(value.trim());
            if (number <= 0) {
                throw new IllegalArgumentException(label + " 0'dan b\u00fcy\u00fck olmal\u0131d\u0131r.");
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " ge\u00e7erli bir ondal\u0131kl\u0131 say\u0131 olmal\u0131d\u0131r.");
        }
    }

    private int parsePositiveInt(String value, String label) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) {
                throw new IllegalArgumentException(label + " 0'dan b\u00fcy\u00fck olmal\u0131d\u0131r.");
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(label + " ge\u00e7erli bir tam say\u0131 olmal\u0131d\u0131r.");
        }
    }
}
