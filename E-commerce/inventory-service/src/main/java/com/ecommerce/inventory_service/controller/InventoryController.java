package com.ecommerce.inventory_service.controller;

import com.ecommerce.inventory_service.model.Inventory;
import com.ecommerce.inventory_service.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private final InventoryService inventoryService;
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/check/{productId}/{quantity}")
    public boolean checkStock(@PathVariable Long productId, @PathVariable int quantity) {
        return inventoryService.checkStock(productId, quantity);
    }

    @PostMapping("/reduce")
    public ResponseEntity<Map<String,String>> reduceStock(@RequestBody Map<String,Object> req) {
        Long productId = Long.valueOf(req.get("productId").toString());
        int quantity = Integer.parseInt(req.get("quantity").toString());
        boolean success = inventoryService.reduceStock(productId, quantity);
        return success ? ResponseEntity.ok(Map.of("status","OK"))
                : ResponseEntity.badRequest().body(Map.of("status","FAILED"));
    }

    @PostMapping("/add")
    public Inventory addStock(@RequestBody Map<String,Object> req) {
        Long productId = Long.valueOf(req.get("productId").toString());
        int quantity = Integer.parseInt(req.get("quantity").toString());
        return inventoryService.addStock(productId, quantity);
    }
}
