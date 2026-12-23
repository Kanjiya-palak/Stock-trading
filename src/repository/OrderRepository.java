package repository;

import java.util.ArrayList;
import java.util.List;

import model.Order;

public class OrderRepository {

    private List<Order> orders = new ArrayList<>();

    private long nextOrderId = 1;

    public Order save(Order order) {
        orders.add(order);
        return order;
    }

    public long generateOrderId() {
        return nextOrderId++;
    }

    public List<Order> findByUserId(long userId) {

        return orders.stream()
                .filter(order -> order.getUserId() == userId)
                .toList();
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders);
    }
}