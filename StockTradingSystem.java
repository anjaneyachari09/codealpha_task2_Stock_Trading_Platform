import java.io.*;
import java.util.*;

// ----- Stock Class -----
class Stock {
    private String symbol;
    private double price;

    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getPrice() {
        return price;
    }

    // Simulate price change
    public void updatePrice() {
        double change = (Math.random() - 0.5) * 10; // -5 to +5
        price = Math.max(1, price + change);
    }

    @Override
    public String toString() {
        return symbol + " : $" + String.format("%.2f", price);
    }
}

// ----- Transaction Class -----
class Transaction {
    private String type; // BUY or SELL
    private String stockSymbol;
    private int quantity;
    private double price;
    private Date date;

    public Transaction(String type, String stockSymbol, int quantity, double price) {
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return date + " | " + type + " " + quantity + " " + stockSymbol + " @ $" + price;
    }
}

// ----- Portfolio/User Class -----
class Portfolio {
    private Map<String, Integer> holdings;
    private double cash;
    private List<Transaction> history;

    public Portfolio(double startingCash) {
        this.cash = startingCash;
        this.holdings = new HashMap<>();
        this.history = new ArrayList<>();
    }

    public void buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost <= cash) {
            holdings.put(stock.getSymbol(),
                    holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
            cash -= cost;
            history.add(new Transaction("BUY", stock.getSymbol(), quantity, stock.getPrice()));
            System.out.println("✅ Bought " + quantity + " shares of " + stock.getSymbol());
        } else {
            System.out.println("❌ Not enough cash!");
        }
    }

    public void sellStock(Stock stock, int quantity) {
        int owned = holdings.getOrDefault(stock.getSymbol(), 0);
        if (quantity <= owned) {
            holdings.put(stock.getSymbol(), owned - quantity);
            cash += stock.getPrice() * quantity;
            history.add(new Transaction("SELL", stock.getSymbol(), quantity, stock.getPrice()));
            System.out.println("✅ Sold " + quantity + " shares of " + stock.getSymbol());
        } else {
            System.out.println("❌ Not enough shares!");
        }
    }

    public void displayPortfolio(Map<String, Stock> market) {
        System.out.println("\n--- Portfolio ---");
        System.out.println("Cash: $" + String.format("%.2f", cash));
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            double price = market.get(symbol).getPrice();
            System.out.println(symbol + " - " + qty + " shares @ $" + String.format("%.2f", price));
        }
        System.out.println("Total Value: $" + String.format("%.2f", getTotalValue(market)));
    }

    public double getTotalValue(Map<String, Stock> market) {
        double value = cash;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            value += entry.getValue() * market.get(entry.getKey()).getPrice();
        }
        return value;
    }

    public void displayHistory() {
        System.out.println("\n--- Transaction History ---");
        for (Transaction t : history) {
            System.out.println(t);
        }
    }

    // Optional File I/O persistence
    public void saveToFile(String filename) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("Cash:" + cash + "\n");
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                bw.write(entry.getKey() + ":" + entry.getValue() + "\n");
            }
        }
    }

    public void loadFromFile(String filename) throws IOException {
        holdings.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Cash:")) {
                    cash = Double.parseDouble(line.split(":")[1]);
                } else {
                    String[] parts = line.split(":");
                    holdings.put(parts[0], Integer.parseInt(parts[1]));
                }
            }
        }
    }
}

// ----- Main Trading System -----
public class StockTradingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Market setup
        Map<String, Stock> market = new HashMap<>();
        market.put("AAPL", new Stock("AAPL", 150));
        market.put("GOOG", new Stock("GOOG", 2800));
        market.put("TSLA", new Stock("TSLA", 700));
        market.put("AMZN", new Stock("AMZN", 3400));

        Portfolio portfolio = new Portfolio(10000); // starting cash

        while (true) {
            // Update stock prices
            for (Stock s : market.values()) s.updatePrice();

            System.out.println("\n===== Stock Trading Simulator =====");
            System.out.println("1. View Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Save Portfolio");
            System.out.println("7. Load Portfolio");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\n--- Market Data ---");
                    for (Stock s : market.values()) {
                        System.out.println(s);
                    }
                    break;
                case 2:
                    System.out.print("Enter stock symbol: ");
                    String buySym = sc.next().toUpperCase();
                    if (market.containsKey(buySym)) {
                        System.out.print("Enter quantity: ");
                        int qty = sc.nextInt();
                        portfolio.buyStock(market.get(buySym), qty);
                    } else System.out.println("Stock not found!");
                    break;
                case 3:
                    System.out.print("Enter stock symbol: ");
                    String sellSym = sc.next().toUpperCase();
                    if (market.containsKey(sellSym)) {
                        System.out.print("Enter quantity: ");
                        int qty = sc.nextInt();
                        portfolio.sellStock(market.get(sellSym), qty);
                    } else System.out.println("Stock not found!");
                    break;
                case 4:
                    portfolio.displayPortfolio(market);
                    break;
                case 5:
                    portfolio.displayHistory();
                    break;
                case 6:
                    try {
                        portfolio.saveToFile("portfolio.txt");
                        System.out.println("Portfolio saved to file.");
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;
                case 7:
                    try {
                        portfolio.loadFromFile("portfolio.txt");
                        System.out.println("Portfolio loaded from file.");
                    } catch (IOException e) {
                        System.out.println("Error loading file: " + e.getMessage());
                    }
                    break;
                case 8:
                    System.out.println("Exiting simulator. Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
