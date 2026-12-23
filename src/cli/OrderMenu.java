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
            User user = SessionManager.getInstance().getCurrentUser();

            stockService.getAllStocks();

            System.out.println("\n========== BUY STOCK ==========");

            // Display available stocks
            System.out.printf("%-10s %-25s %-15s%n",
                    "STOCK ID", "COMPANY NAME", "PRICE");

            for (Stock stock : stockService.getAllStocks()) {

                BigDecimal price =
                        stockService.getStockPrice(stock.getStockID());

                System.out.printf("%-10d %-25s Rs. %-10s%n",
                        stock.getStockID(),
                        stock.getStockName(),
                        price.toPlainString());
            }

            System.out.print("\nEnter Stock ID: ");
            long stockId = Long.parseLong(scanner.nextLine().trim());

            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());

            Order order = orderService.buyStock(
                    user.getUserId(),
                    stockId,
                    quantity
            );

            System.out.println("\nStock purchased successfully!");

            displayOrderDetails(order);

        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numeric values.");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // SELL STOCK
    public void sellStock() {

        try {
            User user = SessionManager.getInstance().getCurrentUser();

            System.out.println("\n========== SELL STOCK ==========");

            System.out.print("Enter Stock ID: ");
            long stockId = Long.parseLong(scanner.nextLine().trim());

            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());

            Order order = orderService.sellStock(
                    user.getUserId(),
                    stockId,
                    quantity
            );

            System.out.println("\nStock sold successfully!");

            displayOrderDetails(order);

        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numeric values.");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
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
}