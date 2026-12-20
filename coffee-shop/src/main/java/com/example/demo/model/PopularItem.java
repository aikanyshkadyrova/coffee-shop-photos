package com.example.demo.model;

/**
 * Statistics row for the admin dashboard: how many times an item was ordered.
 */
public class PopularItem {
    private final String name;
    private final int totalQuantity;

    public PopularItem(String name, int totalQuantity) {
        this.name = name;
        this.totalQuantity = totalQuantity;
    }

    public String getName() { return name; }
    public int getTotalQuantity() { return totalQuantity; }

    @Override
    public String toString() {
        return name + " (" + totalQuantity + ")";
    }
}
