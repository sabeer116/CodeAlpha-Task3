import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

class Stock {
    String symbol;
    double price;
    int quantity;

    public Stock(String symbol, double price, int quantity) {
        this.symbol = symbol.toUpperCase();
        this.price = price;
        this.quantity = quantity;
    }
}

public class StockTradingPlatformGUI extends JFrame {
    private ArrayList<Stock> portfolio = new ArrayList<>();
    private DefaultTableModel marketModel, portfolioModel;
    private JTable marketTable, portfolioTable;
    private JTextField symbolField, priceField, quantityField;

    public StockTradingPlatformGUI() {
        setTitle("📈 Stock Trading Platform");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // Market Tab
        JPanel marketPanel = new JPanel(new BorderLayout(10, 10));
        marketModel = new DefaultTableModel(new String[]{"Symbol", "Price"}, 0);
        marketTable = new JTable(marketModel);
        marketTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        marketTable.setRowHeight(25);

        marketPanel.add(new JScrollPane(marketTable), BorderLayout.CENTER);
        tabs.add("Market", marketPanel);

        // Portfolio Tab
        JPanel portfolioPanel = new JPanel(new BorderLayout(10, 10));
        portfolioModel = new DefaultTableModel(new String[]{"Symbol", "Price", "Quantity"}, 0);
        portfolioTable = new JTable(portfolioModel);
        portfolioTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        portfolioTable.setRowHeight(25);

        portfolioPanel.add(new JScrollPane(portfolioTable), BorderLayout.CENTER);
        tabs.add("Portfolio", portfolioPanel);

        // Trade Tab
        JPanel tradePanel = new JPanel(new GridBagLayout());
        tradePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        symbolField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();

        JButton buyButton = new JButton("Buy");
        JButton sellButton = new JButton("Sell");

        buyButton.setBackground(new Color(0, 153, 76));
        buyButton.setForeground(Color.WHITE);
        sellButton.setBackground(new Color(204, 0, 0));
        sellButton.setForeground(Color.WHITE);

        // Adding components to Trade Panel
        gbc.gridx = 0; gbc.gridy = 0;
        tradePanel.add(new JLabel("Stock Symbol:"), gbc);
        gbc.gridx = 1;
        tradePanel.add(symbolField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        tradePanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        tradePanel.add(priceField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        tradePanel.add(new JLabel("Quantity:"), gbc);
        gbc.gridx = 1;
        tradePanel.add(quantityField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        tradePanel.add(buyButton, gbc);
        gbc.gridx = 1;
        tradePanel.add(sellButton, gbc);

        tabs.add("Trade", tradePanel);

        add(tabs, BorderLayout.CENTER);

        // Button Actions
        buyButton.addActionListener(e -> buyStock());
        sellButton.addActionListener(e -> sellStock());

        // Auto-fill price when selecting from market
        marketTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = marketTable.getSelectedRow();
            if (selectedRow >= 0) {
                symbolField.setText(marketModel.getValueAt(selectedRow, 0).toString());
                priceField.setText(marketModel.getValueAt(selectedRow, 1).toString());
            }
        });

        // Sample Market Data
        addMarketStock("AAPL", 150.0);
        addMarketStock("GOOGL", 2800.0);
        addMarketStock("TSLA", 720.0);
        addMarketStock("AMZN", 3300.0);
    }

    private void addMarketStock(String symbol, double price) {
        marketModel.addRow(new Object[]{symbol, price});
    }

    private void buyStock() {
        try {
            String symbol = symbolField.getText().trim().toUpperCase();
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(quantityField.getText().trim());

            if (symbol.isEmpty() || qty <= 0) {
                JOptionPane.showMessageDialog(this, "Enter valid stock details.");
                return;
            }

            boolean found = false;
            for (int i = 0; i < portfolio.size(); i++) {
                Stock s = portfolio.get(i);
                if (s.symbol.equals(symbol)) {
                    s.quantity += qty;
                    portfolioModel.setValueAt(s.quantity, i, 2);
                    found = true;
                    break;
                }
            }
            if (!found) {
                portfolio.add(new Stock(symbol, price, qty));
                portfolioModel.addRow(new Object[]{symbol, price, qty});
            }

            JOptionPane.showMessageDialog(this, "✅ Stock bought successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input. Please check price and quantity.");
        }
    }

    private void sellStock() {
        String symbol = symbolField.getText().trim().toUpperCase();
        if (symbol.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a stock symbol to sell.");
            return;
        }

        boolean found = false;
        for (int i = 0; i < portfolio.size(); i++) {
            Stock s = portfolio.get(i);
            if (s.symbol.equals(symbol)) {
                portfolio.remove(i);
                portfolioModel.removeRow(i);
                JOptionPane.showMessageDialog(this, "💰 Stock sold successfully!");
                found = true;
                break;
            }
        }
        if (!found) {
            JOptionPane.showMessageDialog(this, "❌ Stock not found in portfolio.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StockTradingPlatformGUI().setVisible(true));
    }
}
