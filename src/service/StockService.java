package service;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Stock;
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

      Stock tcs = stockRepository.save(
            new Stock(stockRepository.generateStockId(), "TCS")
        );

       Stock infosys = stockRepository.save(
            new Stock(stockRepository.generateStockId(), "Infosys")
        );

       Stock reliance = stockRepository.save(
            new Stock(stockRepository.generateStockId(), "Reliance")
        );

        stockPrices.put(tcs.getStockID(), new BigDecimal("3500.00"));
        stockPrices.put(infosys.getStockID(), new BigDecimal("1800.00"));
        stockPrices.put(reliance.getStockID(), new BigDecimal("1250.00"));
    }

    public List<Stock> getAllStocks() {

        return stockRepository.findAll();
    }

    public Stock getStockById(long stockId) {

        return stockRepository.findById(stockId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Stock not found!"
                    )
                );
    }

    public BigDecimal getStockPrice(long stockId) {

        BigDecimal price = stockPrices.get(stockId);

        if (price == null) {
            throw new IllegalArgumentException("Stock price not found!");
        }

        return price;
    }
}
