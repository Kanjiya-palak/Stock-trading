package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {

    private long orderId;
    private long userId;
    private long stockId;
    private OrderType orderType;
    private int quantity;
    private BigDecimal pricePerShare;
    private BigDecimal totalAmount;
    private LocalDateTime orderTime;

    public Order(long orderId, long userId, long stockId,
                 OrderType orderType, int quantity,
                 BigDecimal pricePerShare, BigDecimal totalAmount) {

        this.orderId = orderId;
        this.userId = userId;
        this.stockId = stockId;
        this.orderType = orderType;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.totalAmount = totalAmount;
        this.orderTime = LocalDateTime.now();
    }

    public long getOrderId() {
        return orderId;
    }

    public long getUserId() {
        return userId;
    }

    public long getStockId() {
        return stockId;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPricePerShare() {
        return pricePerShare;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }
}