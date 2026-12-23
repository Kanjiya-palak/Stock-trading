package model;

public class Stock {

    private long stockId;
    private String stockName;
    private String stockLogo;
    private StockType stockType;

    public Stock(long stockId, String stockName,
                 String stockLogo, StockType stockType) {

        this.stockId = stockId;
        this.stockName = stockName;
        this.stockLogo = stockLogo;
        this.stockType = stockType;
    }

    public Stock() {
    }

    public long getStockID() {
        return stockId;
    }

    public void setStockID(long stockId) {
        this.stockId = stockId;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public String getStockLogo() {
        return stockLogo;
    }

    public void setStockLogo(String stockLogo) {
        this.stockLogo = stockLogo;
    }

    public StockType getStockType() {
        return stockType;
    }

    public void setStockType(StockType stockType) {
        this.stockType = stockType;
    }
}