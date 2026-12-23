package service;

import java.math.BigDecimal;
import model.User;
import repository.UserRepository;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public BigDecimal getAvailableBalance(long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found!"));

        return user.getAvailableFunds();
    }

    public void addFunds(long userId, BigDecimal amount) {

        validateAmount(amount);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found!"));

        BigDecimal newBalance = user.getAvailableFunds().add(amount);

        user.setAvailableFunds(newBalance);
        userRepository.update(user);
    }

    public void deductFunds(long userId, BigDecimal amount) {

        validateAmount(amount);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found!"));

        if (user.getAvailableFunds().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }

        BigDecimal newBalance = user.getAvailableFunds().subtract(amount);

        user.setAvailableFunds(newBalance);
        userRepository.update(user);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}