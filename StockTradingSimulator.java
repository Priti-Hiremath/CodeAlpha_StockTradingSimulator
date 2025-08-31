import java.io.*;
import java.util.*;

class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    // Simulate price update (random walk)
    public void updatePrice() {
        double changePercent = (Math.random() - 0.5) * 0.1; // -5% to +5%
        price += price * changePercent;
        if (price < 1) price = 1; // prevent negative/too low prices
    }

    @Override
    public String toString() {
        return symbol + " (" + name + "): $" + String.format("%.2f", price);
    }
}

class Portfolio implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, Integer> holdings; // stock symbol -> quantity
    private double cash;

    public Portfolio(double startingCash) {
        this.cash = startingCash;
        this.holdings = new HashMap<>();
    }

    public double getCash() {
        return cash;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public void buyStock(String symbol, int qty, double price) {
        double cost = price * qty;
        if (cost > cash) {
            System.out.println("Insufficient cash to buy.");
            return;
        }
        cash -= cost;
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + qty);
        System.out.println("Bought " + qty + " shares of " + symbol);
    }

    public void sellStock(String symbol, int qty, double price) {
        int owned = holdings.getOrDefault(symbol, 0);
        if (qty > owned) {
            System.out.println("You don't have enough shares to sell.");
            return;
        }
        holdings.put(symbol, owned - qty);
        if (holdings.get(symbol) == 0) {
            holdings.remove(symbol);
        }
        double revenue = price * qty;
        cash += revenue;
        System.out.println("Sold " + qty + " shares of " + symbol);
    }

    public double getPortfolioValue(Map<String, Stock> marketStocks) {
        double total = cash;
        for (var entry : holdings.entrySet()) {
            Stock s = marketStocks.get(entry.getKey());
            if (s != null) {
                total += s.getPrice() * entry.getValue();
            }
        }
        return total;
    }

    public void printPortfolio(Map<String, Stock> marketStocks) {
        System.out.println("----- Portfolio Summary -----");
        System.out.printf("Cash: $%.2f%n", cash);
        System.out.println("Holdings:");
        if (holdings.isEmpty()) {
            System.out.println("  None");
        } else {
            for (var entry : holdings.entrySet()) {
                Stock s = marketStocks.get(entry.getKey());
                if (s != null) {
                    System.out.printf("  %s: %d shares @ $%.2f each = $%.2f%n",
                        s.getSymbol(), entry.getValue(), s.getPrice(), s.getPrice() * entry.getValue());
                }
            }
        }
        System.out.printf("Total Portfolio Value: $%.2f%n", getPortfolioValue(marketStocks));
        System.out.println("-----------------------------");
    }
}

class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private Portfolio portfolio;

    public User(String username, double startingCash) {
        this.username = username;
        this.portfolio = new Portfolio(startingCash);
    }

    public String getUsername() {
        return username;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }
}

public class StockTradingSimulator {
    private static Scanner scanner = new Scanner(System.in);
    private static Map<String, Stock> marketStocks = new HashMap<>();
    private static User currentUser;

    private static final String DATA_FILE = "portfolio_data.ser";

    public static void main(String[] args) {
        initMarket();
        loadOrCreateUser();

        boolean running = true;
        while (running) {
            updateMarketPrices();
            System.out.println("\nWelcome " + currentUser.getUsername() + "! What would you like to do?");
            System.out.println("1. Display Market Data");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Save & Exit");

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> displayMarket();
                case "2" -> buyStock();
                case "3" -> sellStock();
                case "4" -> currentUser.getPortfolio().printPortfolio(marketStocks);
                case "5" -> {
                    saveUserData();
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void initMarket() {
        marketStocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 150.0));
        marketStocks.put("GOOG", new Stock("GOOG", "Alphabet Inc.", 2800.0));
        marketStocks.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 3500.0));
        marketStocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 700.0));
        marketStocks.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 290.0));
    }

    private static void updateMarketPrices() {
        for (Stock s : marketStocks.values()) {
            s.updatePrice();
        }
    }

    private static void displayMarket() {
        System.out.println("\n--- Market Data ---");
        for (Stock s : marketStocks.values()) {
            System.out.println(s);
        }
    }

    private static void buyStock() {
        System.out.print("Enter stock symbol to buy: ");
        String symbol = scanner.nextLine().toUpperCase();
        Stock stock = marketStocks.get(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found.");
            return;
        }
        System.out.print("Enter quantity to buy: ");
        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine());
            if (qty <= 0) {
                System.out.println("Quantity must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }
        currentUser.getPortfolio().buyStock(symbol, qty, stock.getPrice());
    }

    private static void sellStock() {
        System.out.print("Enter stock symbol to sell: ");
        String symbol = scanner.nextLine().toUpperCase();
        Stock stock = marketStocks.get(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found.");
            return;
        }
        System.out.print("Enter quantity to sell: ");
        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine());
            if (qty <= 0) {
                System.out.println("Quantity must be positive.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }
        currentUser.getPortfolio().sellStock(symbol, qty, stock.getPrice());
    }

    private static void saveUserData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(currentUser);
            System.out.println("Portfolio saved.");
        } catch (IOException e) {
            System.out.println("Failed to save portfolio data: " + e.getMessage());
        }
    }

    private static void loadOrCreateUser() {
        File f = new File(DATA_FILE);
        if (f.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                currentUser = (User) ois.readObject();
                System.out.println("Welcome back, " + currentUser.getUsername() + "!");
                return;
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Failed to load user data, starting fresh.");
            }
        }
        System.out.print("Enter your username to start a new portfolio: ");
        String username = scanner.nextLine();
        currentUser = new User(username, 10000); // Start with $10,000 cash
        System.out.println("New portfolio created for " + username + " with $10,000 starting cash.");
    }
}
