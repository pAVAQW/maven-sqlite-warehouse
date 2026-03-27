// Part.java
package com.warehouse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Part {
    private Long id;
    private String name;
    private String articleNumber;
    private Integer quantity;
    private BigDecimal price;
    private LocalDateTime createdAt;

    public Part() {}

    public Part(String name, String articleNumber, Integer quantity, BigDecimal price) {
        this.name = name;
        this.articleNumber = articleNumber;
        this.quantity = quantity;
        this.price = price;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArticleNumber() { return articleNumber; }
    public void setArticleNumber(String articleNumber) { this.articleNumber = articleNumber; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("ID: %d | Артикул: %s | Название: %s | Кол-во: %d | Цена: %.2f руб.",
                id, articleNumber, name, quantity, price);
    }
}