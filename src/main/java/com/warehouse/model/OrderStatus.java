// OrderStatus.java
package com.warehouse.model;

public enum OrderStatus {
    PENDING("В обработке"),
    IN_PROGRESS("В работе"),
    COMPLETED("Выполнен"),
    CANCELLED("Отменен");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}