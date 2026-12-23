import cli.MainMenu;
import cli.StockMenu;
import cli.FundsMenu;

import repository.*;
import service.*;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // Repositories
        UserRepository userRepository = new UserRepository();
        StockRepository stockRepository = new StockRepository();

        // Services
        AuthService authService = new AuthService(userRepository);
        UserService userService = new UserService(userRepository);
        StockService stockService = new StockService(stockRepository);

        // Initialize predefined stocks
        stockService.initializeStocks();

        // CLI menus
        StockMenu stockMenu = new StockMenu(stockService);
        FundsMenu fundsMenu = new FundsMenu(scanner, userService);

        // Main menu
        MainMenu mainMenu = new MainMenu(
                scanner,
                authService,
                stockMenu,
                fundsMenu
        );

        mainMenu.show();

        scanner.close();
    }
}