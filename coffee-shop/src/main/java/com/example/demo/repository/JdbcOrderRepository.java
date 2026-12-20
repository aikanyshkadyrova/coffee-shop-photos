package com.example.demo.repository;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PopularItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * OrderRepository implemented with JdbcTemplate.
 * An order is saved in two tables: orders (header) and order_item (N:M link to menu_item).
 */
@Repository
public class JdbcOrderRepository implements OrderRepository {

    private static final RowMapper<Order> ORDER_MAPPER = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setPhone(rs.getString("phone"));
        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return order;
    };

    private static final RowMapper<OrderItem> ITEM_MAPPER = (rs, rowNum) -> new OrderItem(
            rs.getLong("menu_item_id"),
            rs.getString("item_name"),
            rs.getInt("quantity"),
            rs.getDouble("price"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Order> findAll() {
        List<Order> orders = jdbcTemplate.query("SELECT * FROM orders ORDER BY id DESC", ORDER_MAPPER);
        for (Order order : orders) {
            order.setItems(findItems(order.getId()));
        }
        return orders;
    }

    @Override
    public Optional<Order> findById(Long id) {
        List<Order> list = jdbcTemplate.query("SELECT * FROM orders WHERE id = ?", ORDER_MAPPER, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Order order = list.get(0);
        order.setItems(findItems(id));
        return Optional.of(order);
    }

    // Items of one order: JOIN order_item with menu_item to get the item name
    private List<OrderItem> findItems(Long orderId) {
        return jdbcTemplate.query(
                "SELECT oi.menu_item_id, m.name AS item_name, oi.quantity, oi.price " +
                "FROM order_item oi JOIN menu_item m ON oi.menu_item_id = m.id " +
                "WHERE oi.order_id = ? ORDER BY m.name",
                ITEM_MAPPER, orderId);
    }

    @Override
    @Transactional // header and items are saved together: all or nothing
    public Long insert(Order order) {
        // 1) insert the order header and get the generated id
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO orders (customer_name, phone, status, created_at) VALUES (?, ?, ?, ?)",
                    new String[]{"ID"});
            ps.setString(1, order.getCustomerName());
            ps.setString(2, order.getPhone());
            ps.setString(3, order.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(order.getCreatedAt()));
            return ps;
        }, keyHolder);
        Long orderId = keyHolder.getKey().longValue();

        // 2) insert every line into order_item (the N:M table)
        for (OrderItem item : order.getItems()) {
            jdbcTemplate.update(
                    "INSERT INTO order_item (order_id, menu_item_id, quantity, price) VALUES (?, ?, ?, ?)",
                    orderId, item.getMenuItemId(), item.getQuantity(), item.getPrice());
        }
        order.setId(orderId);
        return orderId;
    }

    @Override
    public void updateStatus(Long id, OrderStatus status) {
        jdbcTemplate.update("UPDATE orders SET status = ? WHERE id = ?", status.name(), id);
    }

    @Override
    public void deleteById(Long id) {
        // order_item rows are removed automatically (ON DELETE CASCADE)
        jdbcTemplate.update("DELETE FROM orders WHERE id = ?", id);
    }

    @Override
    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        return count == null ? 0 : count;
    }

    @Override
    public int countByStatus(OrderStatus status) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE status = ?", Integer.class, status.name());
        return count == null ? 0 : count;
    }

    @Override
    public double totalRevenue() {
        // money only from completed orders
        Double sum = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(oi.quantity * oi.price), 0) FROM order_item oi " +
                "JOIN orders o ON oi.order_id = o.id WHERE o.status = 'COMPLETED'",
                Double.class);
        return sum == null ? 0 : sum;
    }

    @Override
    public List<PopularItem> findPopularItems(int limit) {
        return jdbcTemplate.query(
                "SELECT m.name, SUM(oi.quantity) AS total FROM order_item oi " +
                "JOIN menu_item m ON oi.menu_item_id = m.id " +
                "JOIN orders o ON oi.order_id = o.id WHERE o.status <> 'CANCELLED' " +
                "GROUP BY m.name ORDER BY total DESC LIMIT ?",
                (rs, rowNum) -> new PopularItem(rs.getString("name"), rs.getInt("total")),
                limit);
    }
}
