package cli;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import model.Order;
import model.Stock;
import model.User;

import service.OrderService;
import service.StockService;

import session.SessionManager;

public class OrderMenu {

    private final Scanner scanner;
    private final OrderService orderService;
    private final StockService stockService;

    public OrderMenu(
            Scanner scanner,
            OrderService orderService,
            StockService stockService) {

        this.scanner = scanner;
        this.orderService = orderService;
        this.stockService = stockService;
    }

    // BUY STOCK
public void buyStock() {

    try {
        displayAvailableStocks();

        System.out.print("Enter Stock ID: ");
        long stockId = Long.parseLong(scanner.nextLine());

        System.out.print("Enter Quantity: ");
        int quantity = Integer.parseInt(scanner.nextLine());

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        // STEP 1: Get the latest stock price
        BigDecimal quotedPrice = stockService.getStockPrice(stockId);

        // STEP 2: Store the time when this price was displayed
        long quoteTime = System.currentTimeMillis();

        // STEP 3: Calculate total amount using quoted price
        BigDecimal totalAmount = quotedPrice.multiply(
                BigDecimal.valueOf(quantity));

        System.out.println("\n========== BUY ORDER ==========");
        System.out.println("Stock ID: " + stockId);
        System.out.println("Price per share: " + quotedPrice);
        System.out.println("Quantity: " + quantity);
        System.out.println("Total Amount: " + totalAmount);
        System.out.println("You have 10 seconds to confirm!");

        System.out.print("Confirm purchase? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Purchase cancelled.");
            return;
        }

        // STEP 5: Check whether 10 seconds have passed
        long currentTime = System.currentTimeMillis();

        long elapsedTime = currentTime - quoteTime;

        if (elapsedTime >= 10000) {
            System.out.println(
                    "Quote expired! Please generate a new quote.");
            return;
        }

        // STEP 6: Execute order using the SAME quoted price
        User user = SessionManager.getInstance().getCurrentUser();

        Order order = orderService.buyStock(
                user.getUserId(),
                stockId,
                quantity,
                quotedPrice
        );

        System.out.println("\nStock purchased successfully!");
        displayOrderDetails(order);

    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
    // SELL STOCK

    public void sellStock() {
        try {
            displayAvailableStocks();

            System.out.print("Enter Stock ID: ");
            long stockId = Long.parseLong(scanner.nextLine());

            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine());

            if (quantity <= 0) {
                throw new IllegalArgumentException(
                        "Quantity must be greater than zero.");
            }

            // STEP 1: Get the latest stock price
            BigDecimal quotedPrice = stockService.getStockPrice(stockId);

            // STEP 2: Store the time when this price was displayed
            long quoteTime = System.currentTimeMillis();

            // STEP 3: Calculate total amount
            BigDecimal totalAmount = quotedPrice.multiply(
                    BigDecimal.valueOf(quantity));

            // STEP 4: Display the quote
            System.out.println("\n========== SELL ORDER ==========");
            System.out.println("Stock ID: " + stockId);
            System.out.println("Price per share: " + quotedPrice);
            System.out.println("Quantity: " + quantity);
            System.out.println("Total Amount: " + totalAmount);
            System.out.println("You have 10 seconds to confirm!");

            System.out.print("Confirm sale? (Y/N): ");
            String confirmation = scanner.nextLine();

            if (!confirmation.equalsIgnoreCase("Y")) {
                System.out.println("Sale cancelled.");
                return;
            }

            // STEP 5: Check whether 10 seconds have passed
            long currentTime = System.currentTimeMillis();

            long elapsedTime = currentTime - quoteTime;

            if (elapsedTime >= 10000) {
                System.out.println(
                        "Quote expired! Please generate a new quote.");
                return;
            }

            // STEP 6: Execute order using the SAME quoted price
            User user = SessionManager.getInstance().getCurrentUser();

            Order order = orderService.sellStock(
                    user.getUserId(),
                    stockId,
                    quantity,
                    quotedPrice
            );

            System.out.println("\nStock sold successfully!");
            displayOrderDetails(order);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    // Display order confirmation
    private void displayOrderDetails(Order order) {

        System.out.println("\n========== ORDER DETAILS ==========");

        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Stock ID: " + order.getStockId());
        System.out.println("Order Type: " + order.getOrderType());
        System.out.println("Quantity: " + order.getQuantity());

        System.out.println("Price Per Share: Rs. "
                + order.getPricePerShare().toPlainString());

        System.out.println("Total Amount: Rs. "
                + order.getTotalAmount().toPlainString());

        System.out.println("Order Time: " + order.getOrderTime());

        System.out.println("===================================");
    }

    // Display user's BUY and SELL order history
public void displayOrderHistory() {

    long userId = SessionManager.getInstance()
            .getCurrentUser()
            .getUserId();

    List<Order> orders = orderService.getUserOrders(userId);

    System.out.println("\n========== ORDER HISTORY ==========");

    if (orders.isEmpty()) {
        System.out.println("You haven't placed any orders yet.");
        return;
    }

    System.out.printf(
            "%-10s %-20s %-10s %-10s %-15s %-15s %-22s%n",
            "ORDER ID",
            "STOCK",
            "TYPE",
            "QUANTITY",
            "PRICE/SHARE",
            "TOTAL",
            "ORDER TIME"
    );

    System.out.println("-----------------------------------------------------------------------------------------------");

    // Display newest orders first
    for (int i = orders.size() - 1; i >= 0; i--) {

        Order order = orders.get(i);

        String stockName = stockService
                .getStockById(order.getStockId())
                .map(Stock::getStockName)
                .orElse("Unknown Stock");

        System.out.printf(
                "%-10d %-20s %-10s %-10d Rs. %-10s Rs. %-10s %-22s%n",
                order.getOrderId(),
                stockName,
                order.getOrderType(),
                order.getQuantity(),
                order.getPricePerShare().toPlainString(),
                order.getTotalAmount().toPlainString(),
                order.getOrderTime().toString()
        );
    }

    System.out.println("-----------------------------------------------------------------------------------------------");
}
private void displayAvailableStocks() {

    System.out.println("\n========== AVAILABLE STOCKS ==========");

    for (Stock stock : stockService.getAllStocks()) {

        BigDecimal price = stockService.getStockPrice(
                stock.getStockID()
        );

        System.out.println(
                "ID: " + stock.getStockID()
                + " | Name: " + stock.getStockName()
                + " | Price: " + price
        );
    }
}
}