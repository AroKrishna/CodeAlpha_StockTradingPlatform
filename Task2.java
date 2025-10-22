import java.util.ArrayList;
import java.util.HashMap;
import java.util.InputMismatchException;
import java.util.Map;
import java.util.Scanner;

// Represents a single stock with symbol, name, and price
class Stock {
    private final String symbol;
    private final String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return String.format("%-5s | %-15s | $%.2f", symbol, name, price);
    }
}

// Represents a user's portfolio
class Portfolio {
    private double balance;
    private final Map<String, Integer> holdings = new HashMap<>();

    public Portfolio(double initialBalance) { this.balance = initialBalance; }

    public double getBalance() { return balance; }

    public boolean buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (cost > balance) return false;
        balance -= cost;
        holdings.put(stock.getSymbol(), holdings.getOrDefault(stock.getSymbol(), 0) + quantity);
        return true;
    }

    public boolean sellStock(Stock stock, int quantity) {
        int owned = holdings.getOrDefault(stock.getSymbol(), 0);
        if (quantity > owned) return false;
        holdings.put(stock.getSymbol(), owned - quantity);
        balance += stock.getPrice() * quantity;
        return true;
    }

    public void displayPortfolio(ArrayList<Stock> market) {
        System.out.println("\n========= PORTFOLIO SUMMARY =========");
        System.out.printf("Available Balance: $%.2f%n", balance);
        if (holdings.isEmpty()) {
            System.out.println("No stocks owned.");
            return;
        }

        double totalValue = 0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            String symbol = entry.getKey();
            int qty = entry.getValue();
            double price = market.stream()
                    .filter(s -> s.getSymbol().equalsIgnoreCase(symbol))
                    .findFirst()
                    .map(Stock::getPrice)
                    .orElse(0.0);
            double value = price * qty;
            totalValue += value;
            System.out.printf("%-5s | Quantity: %d | Current Value: $%.2f%n", symbol, qty, value);
        }
        System.out.printf("Total Portfolio Value (incl. cash): $%.2f%n", totalValue + balance);
    }
}

// Main class
public class Task2 {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ArrayList<Stock> market = new ArrayList<>();

    // Safely read an integer
    private static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("⚠️  Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    // Safely read a double
    private static double readDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return scanner.nextDouble();
            } catch (InputMismatchException e) {
                System.out.println("⚠️  Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    private static void showMarket() {
        System.out.println("\n========= MARKET STOCKS =========");
        System.out.printf("%-5s | %-15s | %-8s%n", "CODE", "NAME", "PRICE");
        System.out.println("--------------------------------------");
        market.forEach(System.out::println);
    }

    private static void simulatePriceFluctuations() {
        for (Stock s : market) {
            double change = (Math.random() - 0.5) * 5; // +/- $2.5
            s.setPrice(Math.max(1, s.getPrice() + change));
        }
    }

    public static void main(String[] args) {
        // Initialize sample stocks
        market.add(new Stock("AAPL", "Apple Inc.", 180.25));
        market.add(new Stock("GOOG", "Google LLC", 2750.40));
        market.add(new Stock("TSLA", "Tesla Motors", 250.70));
        market.add(new Stock("AMZN", "Amazon.com", 135.90));
        market.add(new Stock("MSFT", "Microsoft", 310.10));

        System.out.println("========== STOCK TRADING PLATFORM ==========");
        double initialBalance = readDouble("Enter your initial deposit amount: ");
        Portfolio portfolio = new Portfolio(initialBalance);

        boolean running = true;
        while (running) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Refresh Prices");
            System.out.println("6. Exit");

            int choice = readInt("Choose an option: ");
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1 -> showMarket();

                case 2 -> {
                    showMarket();
                    System.out.print("Enter stock symbol to buy: ");
                    String buySymbol = scanner.nextLine().toUpperCase();
                    Stock buyStock = market.stream()
                            .filter(s -> s.getSymbol().equalsIgnoreCase(buySymbol))
                            .findFirst().orElse(null);
                    if (buyStock == null) {
                        System.out.println("⚠️  Invalid stock symbol!");
                        continue;
                    }
                    int buyQty = readInt("Enter quantity to buy: ");
                    if (portfolio.buyStock(buyStock, buyQty))
                        System.out.println("✅ Purchase successful!");
                    else
                        System.out.println("❌ Not enough balance!");
                }

                case 3 -> {
                    portfolio.displayPortfolio(market);
                    System.out.print("Enter stock symbol to sell: ");
                    String sellSymbol = scanner.nextLine().toUpperCase();
                    Stock sellStock = market.stream()
                            .filter(s -> s.getSymbol().equalsIgnoreCase(sellSymbol))
                            .findFirst().orElse(null);
                    if (sellStock == null) {
                        System.out.println("⚠️  Invalid stock symbol!");
                        continue;
                    }
                    int sellQty = readInt("Enter quantity to sell: ");
                    if (portfolio.sellStock(sellStock, sellQty))
                        System.out.println("✅ Sale successful!");
                    else
                        System.out.println("❌ Not enough shares to sell!");
                }

                case 4 -> portfolio.displayPortfolio(market);

                case 5 -> {
                    simulatePriceFluctuations();
                    System.out.println("📈 Stock prices refreshed!");
                }

                case 6 -> {
                    System.out.println("💰 Exiting... Final portfolio summary:");
                    portfolio.displayPortfolio(market);
                    System.out.println("Thank you for trading!");
                    running = false;
                }

                default -> System.out.println("⚠️  Invalid choice. Try again.");
            }
        }
    }
}
