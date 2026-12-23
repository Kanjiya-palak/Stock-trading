package service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import model.Stock;
import model.StockType;

import repository.StockRepository;

public class StockService {

    private final StockRepository stockRepository;

    private final Map<Long, BigDecimal> stockPrices = new HashMap<>();

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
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

        BigDecimal price = stockPrices.get(stockId);

        if (price == null) {
            throw new IllegalArgumentException("Stock price not found!");
        }

        return price;
    }
}