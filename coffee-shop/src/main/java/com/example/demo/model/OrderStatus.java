package com.example.demo.model;

import java.util.List;

/**
 * Order life cycle:
 * NEW -> PREPARING -> READY -> COMPLETED
 * NEW or PREPARING -> CANCELLED
 */
public enum OrderStatus {
    NEW, PREPARING, READY, COMPLETED, CANCELLED;

    /** Business rule: which statuses can come next after this one. */
    public List<OrderStatus> nextStatuses() {
        switch (this) {
            case NEW:       return List.of(PREPARING, CANCELLED);
            case PREPARING: return List.of(READY, CANCELLED);
            case READY:     return List.of(COMPLETED);
            default:        return List.of(); // COMPLETED and CANCELLED are final
        }
    }

    public boolean canChangeTo(OrderStatus next) {
        return nextStatuses().contains(next);
    }
}
