package com.example.demo.model;

import java.util.Objects;

/**
 * One line of an order: which menu item and how many.
 * This is the "link" of the N:M relationship between Order and MenuItem.
 * The price is saved at the moment of ordering, so later price changes do not change old orders.
 */
public class OrderItem {
    private Long menuItemId;
    private String menuItemName;
    private int quantity;
    private double price;

    public OrderItem() {
    }

    public OrderItem(Long menuItemId, String menuItemName, int quantity, double price) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.quantity = quantity;
        this.price = price;
    }

    /** price x quantity */
    public double getSubtotal() {
        return price * quantity;
    }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        OrderItem other = (OrderItem) o;
        return Objects.equals(menuItemId, other.menuItemId) && quantity == other.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(menuItemId, quantity);
    }

    @Override
    public String toString() {
        return menuItemName + " x" + quantity;
    }
}
