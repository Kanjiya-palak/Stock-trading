import cli.*;

import repository.*;
import service.*;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Repositories
        UserRepository userRepository = new UserRepository();
        StockRepository stockRepository = new StockRepository();
        PortfolioHoldingRepository portfolioRepository = new PortfolioHoldingRepository();

        // Services
        AuthService authService = new AuthService(userRepository);
        UserService userService = new UserService(userRepository);
        StockService stockService = new StockService(stockRepository);
        PortfolioService portfolioService = new PortfolioService(portfolioRepository,stockService);

        // Initialize predefined stocks
        stockService.initializeStocks();

        // CLI menus
        StockMenu stockMenu = new StockMenu(stockService);
        FundsMenu fundsMenu = new FundsMenu(scanner, userService);
        PortfolioMenu portfolioMenu = new PortfolioMenu(portfolioService, stockService, userService);

        // Main menu
        MainMenu mainMenu = new MainMenu(
                scanner,
                authService,
                stockMenu,
                fundsMenu,
                portfolioMenu
        );

        mainMenu.show();

        scanner.close();
    }
}