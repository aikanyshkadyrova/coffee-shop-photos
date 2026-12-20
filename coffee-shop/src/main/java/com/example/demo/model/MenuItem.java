package com.example.demo.model;

import java.util.Objects;

/**
 * A dish or drink on the menu.
 * Belongs to one Category (N:1) and can be part of many Orders (N:M via order_item).
 */
public class MenuItem {
    private Long id;
    private String name;
    private String description;
    private double price;
    private boolean available = true;
    private Long categoryId;      // foreign key to category
    private String categoryName;  // filled by JOIN, only for display
    private String imageUrl;      // path to the photo, for example /images/latte.png

    public MenuItem() {
    }

    public MenuItem(Long id, String name, String description, double price, boolean available, Long categoryId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
        this.categoryId = categoryId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem)) return false;
        MenuItem other = (MenuItem) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "MenuItem{id=" + id + ", name='" + name + "', price=" + price + ", available=" + available + "}";
    }
}
