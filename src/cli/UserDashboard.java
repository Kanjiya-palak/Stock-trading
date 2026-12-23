package cli;

import session.SessionManager;
import model.User;
// import repository.UserRepository;
// import service.StockService;
// import service.UserService;

import java.util.Scanner;


public class UserDashboard {

    private Scanner scanner;
    private final StockMenu stockMenu;
    private final FundsMenu fundsMenu;
    private final PortfolioMenu portfolioMenu;
    private final OrderMenu orderMenu;

    public UserDashboard(Scanner scanner, StockMenu stockMenu,  FundsMenu fundsMenu, PortfolioMenu portfolioMenu, OrderMenu orderMenu) {
        this.scanner = scanner;
        this.stockMenu = stockMenu;
        this.fundsMenu = fundsMenu;
        this.portfolioMenu = portfolioMenu;
        this.orderMenu = orderMenu;
    }

    public void show() {

        SessionManager session = SessionManager.getInstance();
        while (session.isLoggedIn()) {

            User user = session.getCurrentUser();

            System.out.println("\n==================================");
            System.out.println("       STOCK TRADING SYSTEM");
            System.out.println("==================================");

            System.out.println("Welcome, " + user.getUsername());

            System.out.println("\n1. View Portfolio");
            System.out.println("2. Add Funds");
            System.out.println("3. View Available Stocks");
            System.out.println("4. Buy Stocks");
            System.out.println("5. Sell Stocks");
            System.out.println("6. Transaction History");
            System.out.println("7. Logout");

            System.out.print("\nEnter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    portfolioMenu.displayPortfolio();
                    break;

                case "2":
                    fundsMenu.addFunds(user);
                    break;

                case "3":
                    stockMenu.displayStocks();
                    break;

                case "4":
                    orderMenu.buyStock();
                    break;

                case "5":
                    orderMenu.sellStock();
                    break;

                case "6":
                    orderMenu.displayOrderHistory();
                    break;

                case "7":
                    session.logout();
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}