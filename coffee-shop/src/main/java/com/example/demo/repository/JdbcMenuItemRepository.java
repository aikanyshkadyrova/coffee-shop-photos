package com.example.demo.repository;

import com.example.demo.model.MenuItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MenuItemRepository implemented with JdbcTemplate.
 * Uses a JOIN with category to also get the category name.
 */
@Repository
public class JdbcMenuItemRepository implements MenuItemRepository {

    private static final String SELECT_WITH_CATEGORY =
            "SELECT m.*, c.name AS category_name FROM menu_item m " +
            "JOIN category c ON m.category_id = c.id ";

    // Converts one row of the result into a MenuItem object
    private static final RowMapper<MenuItem> ROW_MAPPER = (rs, rowNum) -> {
        MenuItem item = new MenuItem(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getDouble("price"),
                rs.getBoolean("available"),
                rs.getLong("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setImageUrl(rs.getString("image_url"));
        return item;
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcMenuItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<MenuItem> findAll() {
        return jdbcTemplate.query(SELECT_WITH_CATEGORY + "ORDER BY m.category_id, m.name", ROW_MAPPER);
    }

    @Override
    public List<MenuItem> findAvailable() {
        return jdbcTemplate.query(SELECT_WITH_CATEGORY + "WHERE m.available = TRUE ORDER BY m.name", ROW_MAPPER);
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        List<MenuItem> list = jdbcTemplate.query(SELECT_WITH_CATEGORY + "WHERE m.id = ?", ROW_MAPPER, id);
        return list.stream().findFirst();
    }

    @Override
    public void insert(MenuItem item) {
        jdbcTemplate.update(
                "INSERT INTO menu_item (name, description, price, available, category_id, image_url) VALUES (?, ?, ?, ?, ?, ?)",
                item.getName(), item.getDescription(), item.getPrice(), item.isAvailable(), item.getCategoryId(),
                item.getImageUrl());
    }

    @Override
    public void update(MenuItem item) {
        jdbcTemplate.update(
                "UPDATE menu_item SET name = ?, description = ?, price = ?, available = ?, category_id = ?, image_url = ? WHERE id = ?",
                item.getName(), item.getDescription(), item.getPrice(), item.isAvailable(),
                item.getCategoryId(), item.getImageUrl(), item.getId());
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM menu_item WHERE id = ?", id);
    }

    @Override
    public int countInOrders(Long menuItemId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_item WHERE menu_item_id = ?", Integer.class, menuItemId);
        return count == null ? 0 : count;
    }
}
