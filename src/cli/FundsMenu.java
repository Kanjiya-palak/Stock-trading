package cli;

import java.math.BigDecimal;
import java.util.Scanner;

import model.User;
import service.UserService;

public class FundsMenu {

    private final Scanner scanner;
    private final UserService userService;

    public FundsMenu(Scanner scanner, UserService userService) {
        this.scanner = scanner;
        this.userService = userService;
    }

    // Display available balance
    public void displayBalance(User user) {

        BigDecimal balance =
                userService.getAvailableBalance(user.getUserId());

        System.out.println("\nAvailable Balance: Rs. " + balance);
    }

    // Add funds
    public void addFunds(User user) {

        try {
            System.out.print("\nEnter amount to add: Rs. ");

            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

            userService.addFunds(user.getUserId(), amount);

            System.out.println("Funds added successfully!");

            displayBalance(user);

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid amount.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}