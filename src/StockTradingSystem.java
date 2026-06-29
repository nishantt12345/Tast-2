import java.io.*;
import java.util.*;

//--------------------- Stock Class ---------------------
class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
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

    public void updatePrice() {
        double change = (Math.random() * 10 - 5) / 100; // -5% to +5%
        price = Math.round(price * (1 + change) * 100.0) / 100.0;
    }
}

//--------------------- Transaction Class ---------------------
class Transaction {
    private String type;
    private String symbol;
    private int quantity;
    private double price;
    private Date date;

    public Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return date + " | " + type + " | " + symbol +
                " | Qty: " + quantity + " | Price: ₹" + price;
    }
}

//--------------------- Holding Class ---------------------
class Holding implements Serializable {
    int quantity;
    double buyPrice;

    Holding(int quantity, double buyPrice) {
        this.quantity = quantity;
        this.buyPrice = buyPrice;
    }
}

//--------------------- Portfolio Class ---------------------
class Portfolio implements Serializable {

    private double cash = 100000;
    private HashMap<String, Holding> holdings = new HashMap<>();
    private ArrayList<Transaction> transactions = new ArrayList<>();

    public void buyStock(Stock stock, int qty) {

        double cost = stock.getPrice() * qty;

        if (cost > cash) {
            System.out.println("Insufficient Balance!");
            return;
        }

        cash -= cost;

        if (holdings.containsKey(stock.getSymbol())) {
            holdings.get(stock.getSymbol()).quantity += qty;
        } else {
            holdings.put(stock.getSymbol(),
                    new Holding(qty, stock.getPrice()));
        }

        transactions.add(new Transaction(
                "BUY",
                stock.getSymbol(),
                qty,
                stock.getPrice()));

        System.out.println("Stock Purchased.");
    }

    public void sellStock(Stock stock, int qty) {

        if (!holdings.containsKey(stock.getSymbol())) {
            System.out.println("Stock not owned.");
            return;
        }

        Holding h = holdings.get(stock.getSymbol());

        if (h.quantity < qty) {
            System.out.println("Not enough shares.");
            return;
        }

        cash += stock.getPrice() * qty;

        h.quantity -= qty;

        if (h.quantity == 0)
            holdings.remove(stock.getSymbol());

        transactions.add(new Transaction(
                "SELL",
                stock.getSymbol(),
                qty,
                stock.getPrice()));

        System.out.println("Stock Sold.");
    }

    public void showPortfolio(HashMap<String, Stock> market) {

        System.out.println("\n------ Portfolio ------");
        System.out.println("Cash : ₹" + cash);

        double total = cash;
        double invested = 0;

        if (holdings.isEmpty()) {
            System.out.println("No Stocks Owned.");
        }

        for (String symbol : holdings.keySet()) {

            Holding h = holdings.get(symbol);
            Stock stock = market.get(symbol);

            double value = stock.getPrice() * h.quantity;

            invested += h.buyPrice * h.quantity;
            total += value;

            System.out.println(symbol +
                    " Qty:" + h.quantity +
                    " Current Price: ₹" + stock.getPrice() +
                    " Value: ₹" + value);
        }

        System.out.println("---------------------------");
        System.out.println("Portfolio Value : ₹" + total);
        System.out.println("Profit/Loss : ₹" + (total - invested - cash));
    }

    public void showTransactions() {

        System.out.println("\nTransaction History");

        if (transactions.isEmpty()) {
            System.out.println("No Transactions.");
            return;
        }

        for (Transaction t : transactions)
            System.out.println(t);
    }

    // Save Portfolio
    public void savePortfolio() {

        try {

            ObjectOutputStream out =
                    new ObjectOutputStream(
                            new FileOutputStream("portfolio.dat"));

            out.writeObject(this);
            out.close();

            System.out.println("Portfolio Saved.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Load Portfolio
    public static Portfolio loadPortfolio() {

        try {

            ObjectInputStream in =
                    new ObjectInputStream(
                            new FileInputStream("portfolio.dat"));

            Portfolio p = (Portfolio) in.readObject();

            in.close();

            System.out.println("Portfolio Loaded.");

            return p;

        } catch (Exception e) {

            System.out.println("No Saved Portfolio Found.");
            return new Portfolio();
        }
    }
}

//--------------------- User Class ---------------------
class User {
    private String name;
    private Portfolio portfolio;

    public User(String name) {
        this.name = name;
        portfolio = new Portfolio();
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }
}

//--------------------- Main Class ---------------------
public class StockTradingSystem {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        HashMap<String, Stock> market = new HashMap<>();

        market.put("AAPL", new Stock("AAPL", "Apple", 190));
        market.put("GOOG", new Stock("GOOG", "Google", 145));
        market.put("TSLA", new Stock("TSLA", "Tesla", 250));
        market.put("MSFT", new Stock("MSFT", "Microsoft", 330));

        Portfolio portfolio = Portfolio.loadPortfolio();

        while (true) {

            System.out.println("\n===== STOCK TRADING SYSTEM =====");
            System.out.println("1. Display Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Transaction History");
            System.out.println("6. Update Market");
            System.out.println("7. Save Portfolio");
            System.out.println("8. Exit");

            System.out.print("Choice : ");
            int ch = sc.nextInt();

            switch (ch) {

                case 1:

                    System.out.println("\nMarket Data");

                    for (Stock s : market.values()) {
                        System.out.println(s.getSymbol() +
                                " - " +
                                s.getName() +
                                " : ₹" +
                                s.getPrice());
                    }

                    break;

                case 2:

                    System.out.print("Symbol: ");
                    String buy = sc.next().toUpperCase();

                    if (!market.containsKey(buy)) {
                        System.out.println("Invalid Stock");
                        break;
                    }

                    System.out.print("Quantity: ");
                    int qty = sc.nextInt();

                    portfolio.buyStock(market.get(buy), qty);

                    break;

                case 3:

                    System.out.print("Symbol: ");
                    String sell = sc.next().toUpperCase();

                    if (!market.containsKey(sell)) {
                        System.out.println("Invalid Stock");
                        break;
                    }

                    System.out.print("Quantity: ");
                    qty = sc.nextInt();

                    portfolio.sellStock(market.get(sell), qty);

                    break;

                case 4:
                    portfolio.showPortfolio(market);
                    break;

                case 5:
                    portfolio.showTransactions();
                    break;

                case 6:

                    for (Stock s : market.values())
                        s.updatePrice();

                    System.out.println("Market Updated.");

                    break;

                case 7:
                    portfolio.savePortfolio();
                    break;

                case 8:
                    System.out.println("Thank You!");
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice");
            }
        }
    }
}