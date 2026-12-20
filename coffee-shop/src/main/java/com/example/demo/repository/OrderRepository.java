package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PopularItem;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for orders and their items (tables orders + order_item).
 */
public interface OrderRepository {
    List<Order> findAll();
    Optional<Order> findById(Long id);
    Long insert(Order order);              // returns the new order id
    void updateStatus(Long id, OrderStatus status);
    void deleteById(Long id);

    // statistics for the admin dashboard (aggregate functions)
    int countAll();
    int countByStatus(OrderStatus status);
    double totalRevenue();
    List<PopularItem> findPopularItems(int limit);
}
