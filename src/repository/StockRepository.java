package repository;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import model.Stock;

public class StockRepository {
    private List<Stock> stocks = new ArrayList<>();

    public Stock save(Stock stock) {
        stocks.add(stock);
        return stock;
    }


    public Optional<Stock> findById(long stockId) {

        return stocks.stream()
                .filter(stock -> stock.getStockID() == stockId)
                .findFirst();
    }

    public long generateStockId() {

        return stocks.stream()
                .mapToLong(Stock::getStockID)
                .max()
                .orElse(0) + 1;
    } 

    public List<Stock> findAll() {
        return new ArrayList<>(stocks);
    }
}
