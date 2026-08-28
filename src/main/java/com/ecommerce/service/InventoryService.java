package com.ecommerce.service;

import com.ecommerce.entity.Inventory;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.InventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class InventoryService {
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    // BUG 1: No transaction management or locking - race condition
    // Multiple threads can check and decrement simultaneously
    public boolean reserveInventory(Product product, Integer quantity) {
        Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
        
        if (optionalInventory.isPresent()) {
            Inventory inventory = optionalInventory.get();
            
            // BUG: Check happens without lock - race condition window
            if (inventory.getAvailableQuantity() >= quantity) {
                // BUG: This window is not atomic - another thread could modify between check and update
                Integer newReserved = inventory.getQuantityReserved() + quantity;
                inventory.setQuantityReserved(newReserved);
                inventoryRepository.save(inventory);
                return true;
            }
        }
        return false;
    }
    
    // BUG 2: Incorrect inventory deduction logic
    public void releaseReservation(Product product, Integer quantity) {
        Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
        
        if (optionalInventory.isPresent()) {
            Inventory inventory = optionalInventory.get();
            // BUG: Should decrease reserved, but this decreases available incorrectly
            inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
            inventoryRepository.save(inventory);
        }
    }
    
    // BUG 3: Logic error - negative quantity check is wrong
    public void confirmInventory(Product product, Integer quantity) {
        Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
        
        if (optionalInventory.isPresent()) {
            Inventory inventory = optionalInventory.get();
            Integer reserved = inventory.getQuantityReserved();
            Integer available = inventory.getQuantityAvailable();
            
            // BUG: The logic should check if reserved >= quantity, not available
            if (available >= quantity) {
                inventory.setQuantityAvailable(available - quantity);
                inventory.setQuantityReserved(Math.max(0, reserved - quantity));
                inventoryRepository.save(inventory);
            }
        }
    }
    
    public Integer getAvailableQuantity(Product product) {
        Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
        return optionalInventory.map(Inventory::getAvailableQuantity).orElse(0);
    }
    
    public void addStock(Product product, Integer quantity) {
        Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
        
        if (optionalInventory.isPresent()) {
            Inventory inventory = optionalInventory.get();
            inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
            inventoryRepository.save(inventory);
        }
    }
}

