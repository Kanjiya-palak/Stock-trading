package model;
import java.math.BigDecimal;

public class Portfolio {
    private long portfolioId;
    private long userId;
    private BigDecimal availableFunds;

    public Portfolio() {

    }

    public Portfolio(long portfolioId, long userId, BigDecimal availableFunds) {
        this.portfolioId = portfolioId;
        this.userId = userId;
        this.availableFunds = availableFunds;
    }

    public long getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(long portfolioId) {
        this.portfolioId = portfolioId;
    }   

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public BigDecimal getAvailableFunds() {
        return availableFunds;
    }

    public void setAvailableFunds(BigDecimal availableFunds) {
        this.availableFunds = availableFunds;
    }
}
