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

        // Read the latest price AFTER user enters quantity
        BigDecimal latestPrice = stockService.getStockPrice(stockId);

        BigDecimal totalAmount = latestPrice.multiply(
                BigDecimal.valueOf(quantity)
        );

        System.out.println("\n----- BUY ORDER -----");
        System.out.println("Latest Price: ₹" + latestPrice);
        System.out.println("Quantity: " + quantity);
        System.out.println("Total Amount: ₹" + totalAmount);

        System.out.print("Confirm purchase? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Purchase cancelled.");
            return;
        }

        User user = SessionManager.getInstance().getCurrentUser();

        Order order = orderService.buyStock(
                user.getUserId(), stockId, quantity
        );

        System.out.println("Stock purchased successfully!");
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

        // Read latest price from file
        BigDecimal latestPrice = stockService.getStockPrice(stockId);

        BigDecimal totalAmount = latestPrice.multiply(
                BigDecimal.valueOf(quantity)
        );

        System.out.println("\n----- SELL ORDER -----");
        System.out.println("Latest Price: ₹" + latestPrice);
        System.out.println("Quantity: " + quantity);
        System.out.println("Total Amount: ₹" + totalAmount);

        System.out.print("Confirm sale? (Y/N): ");
        String confirmation = scanner.nextLine();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Sale cancelled.");
            return;
        }

        User user = SessionManager.getInstance().getCurrentUser();

        Order order = orderService.sellStock(
                user.getUserId(), stockId, quantity
        );

        System.out.println("Stock sold successfully!");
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