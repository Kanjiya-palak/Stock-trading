package model;

public class PortfolioHolding {

    private long holdingId;
    private long userId;
    private long stockId;
    private int quantity;

    public PortfolioHolding(long holdingId, long userId,
                            long stockId, int quantity) {

        this.holdingId = holdingId;
        this.userId = userId;
        this.stockId = stockId;
        this.quantity = quantity;
    }

    public long getHoldingId() {
        return holdingId;
    }

    public long getUserId() {
        return userId;
    }

    public long getStockId() {
        return stockId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}