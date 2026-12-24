package service;

import java.math.BigDecimal;
import java.util.List;

import model.Order;
import model.OrderType;


import repository.OrderRepository;

public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final StockService stockService;
    private final PortfolioService portfolioService;

    public OrderService(
            OrderRepository orderRepository,
            UserService userService,
            StockService stockService,
            PortfolioService portfolioService) {

        this.orderRepository = orderRepository;
        this.userService = userService;
        this.stockService = stockService;
        this.portfolioService = portfolioService;
    }

    // BUY STOCK
    public Order buyStock(long userId, long stockId, int quantity, BigDecimal quotedPrice) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (quotedPrice == null ||
                quotedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid quoted price!");
        }

       stockService.getStockById(stockId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Stock not found!"));

        BigDecimal pricePerShare = quotedPrice;


        BigDecimal totalAmount = pricePerShare.multiply(
                BigDecimal.valueOf(quantity)
        );

        // Deduct money from user's available balance
        userService.deductFunds(userId, totalAmount);

        // Add stock to user's portfolio
        portfolioService.addHolding(userId, stockId, quantity);

        // Create BUY order
        Order order = new Order(
                orderRepository.generateOrderId(),
                userId,
                stockId,
                OrderType.BUY,
                quantity,
                pricePerShare,
                totalAmount
        );

        return orderRepository.save(order);
    }

    // SELL STOCK
    public Order sellStock(long userId, long stockId, int quantity,BigDecimal quotedPrice) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        if (quotedPrice == null ||
                quotedPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid quoted price!");
        }

        stockService.getStockById(stockId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Stock not found!"));

        BigDecimal pricePerShare = quotedPrice;

        BigDecimal totalAmount = pricePerShare.multiply(
                BigDecimal.valueOf(quantity)
        );

        // Reduce stock quantity from portfolio
        portfolioService.reduceHolding(userId, stockId, quantity);

        // Add sale amount to user's available balance
        userService.addFunds(userId, totalAmount);

        // Create SELL order
        Order order = new Order(
                orderRepository.generateOrderId(),
                userId,
                stockId,
                OrderType.SELL,
                quantity,
                pricePerShare,
                totalAmount
        );

        return orderRepository.save(order);
    }

    // Get all orders of a particular user
    public List<Order> getUserOrders(long userId) {
        return orderRepository.findByUserId(userId);
    }
}