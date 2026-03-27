package com.warehouse.dao;

import com.warehouse.model.Part;
import java.util.List;
import java.util.Optional;

public interface PartDAO {
    Part create(Part part);
    Optional<Part> findById(Long id);
    List<Part> findAll();
    List<Part> searchByName(String name);
    Part update(Part part);
    boolean delete(Long id);
    boolean updateQuantity(Long id, int quantity);
    boolean checkAvailability(Long id, int requestedQuantity);
}