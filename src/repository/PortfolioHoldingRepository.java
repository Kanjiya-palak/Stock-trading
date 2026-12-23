package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.PortfolioHolding;

public class PortfolioHoldingRepository {

    private List<PortfolioHolding> holdings = new ArrayList<>();

    private long nextHoldingId = 1;

    public PortfolioHolding save(PortfolioHolding holding) {
        holdings.add(holding);
        return holding;
    }

    public Optional<PortfolioHolding> findByUserIdAndStockId(
            long userId, long stockId) {

        return holdings.stream()
                .filter(h -> h.getUserId() == userId
                          && h.getStockId() == stockId)
                .findFirst();
    }

    public List<PortfolioHolding> findByUserId(long userId) {

        return holdings.stream()
                .filter(h -> h.getUserId() == userId)
                .toList();
    }

    public long generateHoldingId() {
        return nextHoldingId++;
    }

    public void update(PortfolioHolding updatedHolding) {

        for (int i = 0; i < holdings.size(); i++) {

            if (holdings.get(i).getHoldingId()
                    == updatedHolding.getHoldingId()) {

                holdings.set(i, updatedHolding);
                return;
            }
        }

        throw new IllegalArgumentException("Holding not found!");
    }

    public void delete(PortfolioHolding holding) {
        holdings.remove(holding);
    }
}