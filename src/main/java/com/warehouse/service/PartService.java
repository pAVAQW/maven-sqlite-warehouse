package com.warehouse.service;

import com.warehouse.dao.PartDAO;
import com.warehouse.dao.impl.PartDAOImpl;
import com.warehouse.model.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class PartService {
    private static final Logger logger = LoggerFactory.getLogger(PartService.class);
    private final PartDAO partDAO;

    public PartService() {
        this.partDAO = new PartDAOImpl();
    }

    public Part addPart(Part part) {
        logger.info("Adding new part: I LOVE NANA");
        logger.info("Adding new part: {}", part.getArticleNumber());
        return partDAO.create(part);
    }

    public Optional<Part> getPartById(Long id) {
        return partDAO.findById(id);
    }

    public List<Part> getAllParts() {
        return partDAO.findAll();
    }

    public List<Part> searchPartsByName(String name) {
        return partDAO.searchByName(name);
    }

    public Part updatePart(Part part) {
        return partDAO.update(part);
    }

    public boolean deletePart(Long id) {
        return partDAO.delete(id);
    }

    public boolean checkAvailability(Long id, int quantity) {
        return partDAO.checkAvailability(id, quantity);
    }
}