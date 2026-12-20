package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.MenuItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.PopularItem;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Business logic for orders: placing an order, tracking it and changing its status.
 */
@Service
public class OrderService {

    private static final int MAX_QUANTITY = 20;

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    // ===================== CUSTOMER =====================

    /**
     * Places a new order.
     * @param quantities menu item id -> how many pieces
     * @return id of the created order
     */
    public Long placeOrder(String customerName, String phone, Map<Long, Integer> quantities) {
        if (customerName == null || customerName.isBlank()) {
            throw new ValidationException("Please enter your name.");
        }
        if (phone == null || !phone.trim().matches("\\+?[0-9]{9,15}")) {
            throw new ValidationException("Phone must contain 9-15 digits, for example +996700123456.");
        }

        Order order = new Order(customerName.trim(), phone.trim());
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            int quantity = entry.getValue();
            if (quantity == 0) {
                continue; // item not chosen
            }
            if (quantity < 0 || quantity > MAX_QUANTITY) {
                throw new ValidationException("Quantity must be from 1 to " + MAX_QUANTITY + ".");
            }
            MenuItem item = menuItemRepository.findById(entry.getKey())
                    .orElseThrow(() -> new ValidationException("Menu item not found."));
            if (!item.isAvailable()) {
                throw new ValidationException("'" + item.getName() + "' is not available now.");
            }
            // the price is copied into the order (it will not change later)
            order.addItem(new OrderItem(item.getId(), item.getName(), quantity, item.getPrice()));
        }

        if (order.getItems().isEmpty()) {
            throw new ValidationException("Choose at least one item.");
        }
        return orderRepository.insert(order);
    }

    /** The customer sees the order only if the phone number matches. */
    public Order getOrderForCustomer(Long id, String phone) {
        Order order = getById(id);
        if (phone == null || !order.getPhone().equals(phone.trim())) {
            throw new NotFoundException("Order #" + id + " with this phone number was not found");
        }
        return order;
    }

    /** The customer can cancel only a NEW order. */
    public void cancelByCustomer(Long id, String phone) {
        Order order = getOrderForCustomer(id, phone);
        if (order.getStatus() != OrderStatus.NEW) {
            throw new ValidationException("The order is already " + order.getStatus()
                    + " and cannot be cancelled. Please ask the barista.");
        }
        orderRepository.updateStatus(id, OrderStatus.CANCELLED);
    }

    // ===================== ADMIN =====================

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    /** Orders that still need work (for the staff panel): NEW, PREPARING, READY. */
    public List<Order> getActive() {
        List<Order> active = new ArrayList<>();
        for (Order order : orderRepository.findAll()) {
            if (!order.getStatus().nextStatuses().isEmpty()) {
                active.add(order);
            }
        }
        return active;
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order #" + id + " not found"));
    }

    public void changeStatus(Long id, OrderStatus newStatus) {
        Order order = getById(id);
        // Business rule: only allowed transitions (see OrderStatus.nextStatuses)
        if (!order.getStatus().canChangeTo(newStatus)) {
            throw new ValidationException("Status cannot be changed from " + order.getStatus() + " to " + newStatus + ".");
        }
        orderRepository.updateStatus(id, newStatus);
    }

    public void delete(Long id) {
        getById(id);
        orderRepository.deleteById(id);
    }

    // ===================== STATISTICS =====================

    public int countAll() {
        return orderRepository.countAll();
    }

    public int countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    public double totalRevenue() {
        return orderRepository.totalRevenue();
    }

    public List<PopularItem> popularItems() {
        return orderRepository.findPopularItems(3);
    }
}
