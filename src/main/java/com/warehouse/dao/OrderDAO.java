package com.warehouse.dao;

import com.warehouse.model.Order;
import com.warehouse.model.OrderStatus;
import java.util.List;
import java.util.Optional;

public interface OrderDAO {
    Order create(Order order);
    Optional<Order> findById(Long id);
    List<Order> findAll();
    List<Order> findByStatus(OrderStatus status);
    Order update(Order order);
    boolean updateStatus(Long id, OrderStatus status);
    boolean delete(Long id);
}