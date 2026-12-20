package com.example.demo.repository;

import com.example.demo.model.MenuItem;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for menu items.
 */
public interface MenuItemRepository {
    List<MenuItem> findAll();
    List<MenuItem> findAvailable();
    Optional<MenuItem> findById(Long id);
    void insert(MenuItem item);
    void update(MenuItem item);
    void deleteById(Long id);
    int countInOrders(Long menuItemId);
}
