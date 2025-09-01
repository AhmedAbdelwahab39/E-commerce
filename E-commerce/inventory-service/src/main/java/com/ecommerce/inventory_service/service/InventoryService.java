package com.ecommerce.inventory_service.service;

import com.ecommerce.inventory_service.model.Inventory;
import com.ecommerce.inventory_service.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // Check availability
    public boolean checkStock(Long productId, int quantity) {
        Optional<Inventory> inv = inventoryRepository.findByProductId(productId);
        return inv.isPresent() && inv.get().getStock() >= quantity;
    }

    // Reduce stock
    public boolean reduceStock(Long productId, int quantity) {
        Optional<Inventory> invOpt = inventoryRepository.findByProductId(productId);
        if (invOpt.isEmpty()) return false;

        Inventory inv = invOpt.get();
        if (inv.getStock() < quantity) return false;

        inv.setStock(inv.getStock() - quantity);
        inventoryRepository.save(inv);
        return true;
    }

    // Add stock
    public Inventory addStock(Long productId, int quantity) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElse(new Inventory(productId, 0));
        inv.setStock(inv.getStock() + quantity);
        return inventoryRepository.save(inv);
    }
}
