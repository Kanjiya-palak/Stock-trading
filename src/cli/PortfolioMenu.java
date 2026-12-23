package cli;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import model.PortfolioHolding;
import model.Stock;
import model.User;

import service.PortfolioService;
import service.StockService;
import service.UserService;

import session.SessionManager;

public class PortfolioMenu {

    private final PortfolioService portfolioService;
    private final StockService stockService;
    private final UserService userService;

    public PortfolioMenu(
            PortfolioService portfolioService,
            StockService stockService,
            UserService userService) {

        this.portfolioService = portfolioService;
        this.stockService = stockService;
        this.userService = userService;
    }

    public void displayPortfolio() {

        User user = SessionManager.getInstance().getCurrentUser();

        long userId = user.getUserId();

        // Get available funds
        BigDecimal availableFunds =
                userService.getAvailableBalance(userId);

        // Get user's stock holdings
        List<PortfolioHolding> holdings =
                portfolioService.getUserPortfolio(userId);

        System.out.println("\n========== MY PORTFOLIO ==========");

        System.out.println(
                "Available Funds: Rs. " + availableFunds.toPlainString()
        );

        System.out.println("-----------------------------------------------");

        if (holdings.isEmpty()) {

            System.out.println("Your portfolio is currently empty.");
            System.out.println("Purchase some stocks to get started!");

            System.out.println("-----------------------------------------------");
            System.out.println("Total Stock Value: Rs. 0.00");
            System.out.println(
                    "Total Account Value: Rs. " + availableFunds.toPlainString()
            );

            return;
        }

        System.out.printf(
                "%-12s %-18s %-12s %-15s %-15s%n",
                "STOCK ID",
                "COMPANY",
                "QUANTITY",
                "STOCK PRICE",
                "TOTAL VALUE"
        );

        System.out.println("--------------------------------------------------------------------------");

        BigDecimal totalPortfolioValue = BigDecimal.ZERO;

        for (PortfolioHolding holding : holdings) {

            Optional<Stock> stockOptional =
                    stockService.getStockById(holding.getStockId());

            if (stockOptional.isEmpty()) {
                System.out.println("Stock not found for holding ID: "
                        + holding.getHoldingId());
                continue;
            }

            Stock stock = stockOptional.get();

            BigDecimal stockPrice =
                    stockService.getStockPrice(holding.getStockId());

            BigDecimal totalValue = stockPrice.multiply(
                    BigDecimal.valueOf(holding.getQuantity())
            );

            totalPortfolioValue =
                    totalPortfolioValue.add(totalValue);

            System.out.printf(
                    "%-12d %-18s %-12d Rs. %-11s Rs. %-11s%n",
                    holding.getStockId(),
                    stock.getStockName(),
                    holding.getQuantity(),
                    stockPrice.toPlainString(),
                    totalValue.toPlainString()
            );
        }

        System.out.println("--------------------------------------------------------------------------");

        System.out.println(
                "Total Stock Value: Rs. " + totalPortfolioValue.toPlainString()
        );

        BigDecimal totalAccountValue =
                availableFunds.add(totalPortfolioValue);

        System.out.println(
                "Available Funds: Rs. " + availableFunds.toPlainString()
        );

        System.out.println(
                "Total Account Value: Rs. " + totalAccountValue.toPlainString()
        );
    }
}