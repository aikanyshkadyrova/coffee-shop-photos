package com.example.demo.repository;

import com.example.demo.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Database operations for categories (abstraction: the service knows only this interface).
 */
public interface CategoryRepository {
    List<Category> findAll();
    Optional<Category> findById(Long id);
    boolean existsByName(String name, Long excludeId);
    void insert(Category category);
    void update(Category category);
    void deleteById(Long id);
    int countMenuItems(Long categoryId);
}
