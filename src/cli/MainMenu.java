package cli;

import model.User;
import service.AuthService;
import session.SessionManager;

import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;
    private final AuthService authService;
    private final StockMenu stockMenu;
    private final FundsMenu fundsMenu;
    private final PortfolioMenu portfolioMenu;
    private final OrderMenu orderMenu;

    public MainMenu(
            Scanner scanner,
            AuthService authService,
            StockMenu stockMenu,
            FundsMenu fundsMenu,
            PortfolioMenu portfolioMenu,
            OrderMenu orderMenu) {

        this.scanner = scanner;
        this.authService = authService;
        this.stockMenu = stockMenu;
        this.fundsMenu = fundsMenu;
        this.portfolioMenu = portfolioMenu;
        this.orderMenu = orderMenu;
    }

    public void show() {

        while (true) {

            System.out.println("\n===== STOCK TRADING SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    registerUser();
                    break;

                case "2":
                    loginUser();
                    break;

                case "3":
                    System.out.println("Goodbye!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void registerUser() {

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {
            User user = authService.register(username, password);

            System.out.println("Registration successful!");
            System.out.println("User ID: " + user.getUserId());

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private void loginUser() {

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        try {
            User user = authService.login(username, password);

            SessionManager session = SessionManager.getInstance();
            session.login(user);

            System.out.println(
                    "Welcome, " + session.getCurrentUser().getUsername()
            );

            UserDashboard dashboard =
                    new UserDashboard(scanner, stockMenu, fundsMenu, portfolioMenu, orderMenu);

            dashboard.show();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}