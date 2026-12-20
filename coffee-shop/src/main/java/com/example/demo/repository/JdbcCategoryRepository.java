package com.example.demo.repository;

import com.example.demo.model.Category;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * CategoryRepository implemented with JdbcTemplate.
 */
@Repository
public class JdbcCategoryRepository implements CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT * FROM category ORDER BY id",
                new BeanPropertyRowMapper<>(Category.class));
    }

    @Override
    public Optional<Category> findById(Long id) {
        List<Category> list = jdbcTemplate.query("SELECT * FROM category WHERE id = ?",
                new BeanPropertyRowMapper<>(Category.class), id);
        return list.stream().findFirst();
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        // excludeId: when editing, the category itself must not count as a duplicate
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM category WHERE LOWER(name) = LOWER(?) AND id <> ?",
                Integer.class, name, excludeId == null ? -1L : excludeId);
        return count != null && count > 0;
    }

    @Override
    public void insert(Category category) {
        jdbcTemplate.update("INSERT INTO category (name, description) VALUES (?, ?)",
                category.getName(), category.getDescription());
    }

    @Override
    public void update(Category category) {
        jdbcTemplate.update("UPDATE category SET name = ?, description = ? WHERE id = ?",
                category.getName(), category.getDescription(), category.getId());
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM category WHERE id = ?", id);
    }

    @Override
    public int countMenuItems(Long categoryId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM menu_item WHERE category_id = ?", Integer.class, categoryId);
        return count == null ? 0 : count;
    }
}
