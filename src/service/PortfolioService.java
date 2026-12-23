package service;

import java.util.List;
import java.util.Optional;

import model.PortfolioHolding;
import model.Stock;

import repository.PortfolioHoldingRepository;

public class PortfolioService {

    private final PortfolioHoldingRepository holdingRepository;
    private final StockService stockService;

    public PortfolioService(
            PortfolioHoldingRepository holdingRepository,
            StockService stockService) {

        this.holdingRepository = holdingRepository;
        this.stockService = stockService;
    }

    // Get all holdings of a particular user
    public List<PortfolioHolding> getUserPortfolio(long userId) {

        return holdingRepository.findByUserId(userId);
    }

    // Add stock to portfolio or increase existing quantity
    public void addHolding(long userId, long stockId, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        Stock stock = stockService.getStockById(stockId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Stock not found!"));

        Optional<PortfolioHolding> existingHolding =
                holdingRepository.findByUserIdAndStockId(userId, stockId);

        if (existingHolding.isPresent()) {

            PortfolioHolding holding = existingHolding.get();

            holding.setQuantity(holding.getQuantity() + quantity);

            holdingRepository.update(holding);

        } else {

            PortfolioHolding newHolding = new PortfolioHolding(
                    holdingRepository.generateHoldingId(),
                    userId,
                    stockId,
                    quantity
            );

            holdingRepository.save(newHolding);
        }
    }

    public void reduceHolding(long userId, long stockId, int quantity) {

    if (quantity <= 0) {
        throw new IllegalArgumentException(
                "Quantity must be greater than zero.");
    }

    PortfolioHolding holding = holdingRepository
            .findByUserIdAndStockId(userId, stockId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "You do not own this stock!"));

    if (holding.getQuantity() < quantity) {
        throw new IllegalArgumentException(
                "You do not have enough shares to sell!");
    }

    int remainingQuantity = holding.getQuantity() - quantity;

    if (remainingQuantity == 0) {

        holdingRepository.delete(holding);

    } else {

        holding.setQuantity(remainingQuantity);
        holdingRepository.update(holding);
    }
}
}