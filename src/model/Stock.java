package model;

public class Stock {
    private long StockID;
    private String StockName;

    public Stock(long stockID, String stockName) {
        this.StockID = stockID;
        this.StockName = stockName;
    }

    public Stock() {

    }

    public String getStockName() {
        return StockName;
    }

    public void setStockName(String stockName) {
        this.StockName = stockName;
    }

    public long getStockID() {
        return StockID;
    }

    public void setStockID(long stockID) {
        this.StockID = stockID;
    }
}
