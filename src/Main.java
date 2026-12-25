import cli.*;
import repository.*;
import service.*;

import java.util.Scanner;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
        PortfolioHoldingRepository portfolioRepository =
                new PortfolioHoldingRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        AuthService authService = new AuthService(userRepository);
        UserService userService = new UserService(userRepository);
        StockFileManager stockFileManager = new StockFileManager();
        StockService stockService = new StockService(stockRepository, stockFileManager);

        PortfolioService portfolioService =
                new PortfolioService(portfolioRepository, stockService);

        OrderService orderService =
                new OrderService(
                        orderRepository,
                        userService,
                        stockService,
                        portfolioService
                );

        // CLI menus
        StockMenu stockMenu = new StockMenu(stockService);

        FundsMenu fundsMenu =
                new FundsMenu(scanner, userService);

        PortfolioMenu portfolioMenu =
                new PortfolioMenu(
                        portfolioService,
                        stockService,
                        userService
                );

        OrderMenu orderMenu =
                new OrderMenu(scanner, orderService, stockService);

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

        try {

            Files.createDirectories(Paths.get("stock-data"));

        } catch (IOException e) {

            System.out.println(
                    "Could not create stock-data directory: "
                            + e.getMessage()
            );

            scanner.close();
            return;
        }

        // Create three independent stock threads
        Thread tcsThread = new Thread(
                createStockTask(
                        "TCS",
                        "3500.00",
                        stockFileManager
                ),
                "TCS-Thread"
        );

        Thread infosysThread = new Thread(
                createStockTask(
                        "INFOSYS",
                        "1800.00",
                        stockFileManager
                ),
                "INFOSYS-Thread"
        );

        Thread relianceThread = new Thread(
                createStockTask(
                        "RELIANCE",
                        "1250.00",
                        stockFileManager
                ),
                "RELIANCE-Thread"
        );

        // Start all stock threads
        tcsThread.start();
        infosysThread.start();
        relianceThread.start();

        try {

            // Display application menu
            mainMenu.show();

        } finally {

            // Stop all stock threads
            tcsThread.interrupt();
            infosysThread.interrupt();
            relianceThread.interrupt();

            // Wait for all threads to finish
            try {

                tcsThread.join();
                infosysThread.join();
                relianceThread.join();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            }

            scanner.close();
        }
    }

    // Stock price generation task
    private static Runnable createStockTask(
            String stockName,
            String initialPrice,
            StockFileManager stockFileManager
    ) {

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

                    // Generate timestamp
                    String time = LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyy-MM-dd HH:mm:ss"
                            )
                    );

                    // Write stock price using write lock
                    stockFileManager.writeStockPrice(
                            stockName,
                            filePath,
                            time + " | " + currentPrice
                    );

                    // Wait for one second
                    Thread.sleep(1000);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } catch (IOException e) {

                    System.out.println(
                            "Error writing " + stockName
                                    + " file: " + e.getMessage()
                    );

                    break;
                }
            }
        };
    }
}
