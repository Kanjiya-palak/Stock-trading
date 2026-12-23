
package cli;

import java.util.List;
import java.math.BigDecimal;

import model.Stock;
import service.StockService;

public class StockMenu {

    private final StockService stockService;

    public StockMenu(StockService stockService) {
        this.stockService = stockService;
    }

    public void displayStocks() {

        List<Stock> stocks = stockService.getAllStocks();

        System.out.println("\n========== AVAILABLE STOCKS ==========");

        System.out.printf(
            "%-12s %-20s %-15s%n",
            "STOCK ID",
            "COMPANY NAME",
            "PRICE"
        );

        System.out.println("-----------------------------------------------");

        for (Stock stock : stocks) {

            BigDecimal price =
                stockService.getStockPrice(stock.getStockID());

            System.out.printf(
                "%-12d %-20s %-15s%n",
                stock.getStockID(),
                stock.getStockName(),
                price.toPlainString()
            );
        }

        System.out.println("-----------------------------------------------");
    }
}
