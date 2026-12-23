import cli.*;
import repository.*;
import service.*;
import java.util.Scanner;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Repositories
        UserRepository userRepository = new UserRepository();
        StockRepository stockRepository = new StockRepository();
        PortfolioHoldingRepository portfolioRepository = new PortfolioHoldingRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        AuthService authService = new AuthService(userRepository);
        UserService userService = new UserService(userRepository);
        StockService stockService = new StockService(stockRepository);
        PortfolioService portfolioService = new PortfolioService(portfolioRepository,stockService);
        OrderService orderService = new OrderService(orderRepository, userService, stockService, portfolioService);

        // Initialize predefined stocks
        stockService.initializeStocks();

        // CLI menus
        StockMenu stockMenu = new StockMenu(stockService);
        FundsMenu fundsMenu = new FundsMenu(scanner, userService);
        PortfolioMenu portfolioMenu = new PortfolioMenu(portfolioService, stockService, userService);
        OrderMenu orderMenu = new OrderMenu(scanner, orderService, stockService);

        // Main menu
        MainMenu mainMenu = new MainMenu(
                scanner,
                authService,
                stockMenu,
                fundsMenu,
                portfolioMenu,
                orderMenu

        );

        // Initialize predefined stocks
        stockService.initializeStocks();

        // Create stock data directory
        try {
            Files.createDirectories(Paths.get("stock-data"));
        } catch (IOException e) {
            System.out.println("Could not create stock-data directory.");
            return;
        }

        // Create three independent threads
        Thread tcsThread = new Thread(
                createStockTask("TCS", "3500.00")
        );

        Thread infosysThread = new Thread(
                createStockTask("INFOSYS", "1800.00")
        );

        Thread relianceThread = new Thread(
                createStockTask("RELIANCE", "1250.00")
        );

        // Start all threads
        tcsThread.start();
        infosysThread.start();
        relianceThread.start();

        // Your existing CLI menu
        mainMenu.show();

        // Stop threads when application exits
        tcsThread.interrupt();
        infosysThread.interrupt();
        relianceThread.interrupt();

        try {
            tcsThread.join();
            infosysThread.join();
            relianceThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        scanner.close();

    }
    private static Runnable createStockTask(String stockName, String initialPrice) {

    return () -> {

        BigDecimal currentPrice = new BigDecimal(initialPrice);
        Random random = new Random();

        Path filePath = Paths.get(
                "stock-data",
                stockName.toLowerCase() + "_stock_values.txt"
        );

        while (!Thread.currentThread().isInterrupted()) {

            try {
                // Generate a small price fluctuation
                double percentageChange =
                        (random.nextDouble() * 0.002) - 0.001;

                BigDecimal change = currentPrice.multiply(
                        BigDecimal.valueOf(percentageChange)
                );

                currentPrice = currentPrice.add(change)
                        .setScale(2, RoundingMode.HALF_UP);

                String time = LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                );

                // Prepare file content
                String data = "Time: " + time +
                        "\nStock: " + stockName +
                        "\nPrice: " + currentPrice;

                Files.writeString(
                        filePath,
                        time + " | " + currentPrice + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
                // System.out.println(stockName + " updated: " + currentPrice);

                Thread.sleep(1000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

            } catch (IOException e) {
                System.out.println("Error writing " + stockName + " file: "
                        + e.getMessage());
                break;
            }
        }
    };
}
}