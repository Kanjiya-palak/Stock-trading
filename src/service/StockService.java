package service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import model.Stock;
import model.StockType;

import repository.StockRepository;

public class StockService {

    private final StockRepository stockRepository;
    private final StockFileManager stockFileManager;

    private final Map<Long, BigDecimal> stockPrices = new HashMap<>();

    public StockService(StockRepository stockRepository, StockFileManager stockFileManager) {
        this.stockRepository = stockRepository;
        this.stockFileManager = stockFileManager;
    }

    public void initializeStocks() {

        if (!stockRepository.findAll().isEmpty()) {
            return;
        }

        Stock cs = stockRepository.save(
                new Stock(
                        stockRepository.generateStockId(),
                        "Tata Consultancy Services",
                        "TCS",
                        StockType.IT
                )
        );

        Stock infosys = stockRepository.save(
                new Stock(
                        stockRepository.generateStockId(),
                        "Infosys",
                        "INFY",
                        StockType.IT
                )
        );

        Stock reliance = stockRepository.save(
                new Stock(
                        stockRepository.generateStockId(),
                        "Reliance Industries",
                        "RELIANCE",
                        StockType.ENERGY
                )
        );

        stockPrices.put(cs.getStockID(), new BigDecimal("3500.00"));

        stockPrices.put(infosys.getStockID(), new BigDecimal("1800.00"));

        stockPrices.put(reliance.getStockID(), new BigDecimal("1250.00"));
    }

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Optional<Stock> getStockById(long stockId) {
        return stockRepository.findById(stockId);
    }

    public BigDecimal getStockPrice(long stockId) {

        Stock stock = stockRepository.findById(stockId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Stock not found!")
                );

        String fileName;
        String stockName;

        switch (stock.getStockLogo().toUpperCase()) {

            case "TCS":
                fileName = "tcs_stock_values.txt";
                stockName = "TCS";
                break;

            case "INFY":
                fileName = "infosys_stock_values.txt";
                stockName = "INFOSYS";
                break;

            case "RELIANCE":
                fileName = "reliance_stock_values.txt";
                stockName = "RELIANCE";
                break;

            default:
                throw new IllegalArgumentException("Unknown stock!");
        }

        Path filePath = Paths.get("stock-data", fileName);

        try {

            // Read using ReentrantReadWriteLock
            String latestLine = stockFileManager.readLatestStockPrice(
                    stockName,
                    filePath
            );

            if (latestLine.equals("No stock data available")) {
                throw new IllegalStateException("No stock price available!");
            }

            String[] parts = latestLine.split("\\|");

            if (parts.length == 2) {
                return new BigDecimal(parts[1].trim());
            }

            throw new IllegalStateException("Invalid stock data!");

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to read stock price file!", e
            );
        }
    }
}