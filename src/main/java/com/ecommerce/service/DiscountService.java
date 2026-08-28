package com.ecommerce.service;

import org.springframework.stereotype.Service;

@Service
public class DiscountService {
    
    // BUG 4: Discount calculation for premium customers is wrong
    // Premium customers should get an additional discount but don't
    public Double calculateDiscount(Double subtotal, Boolean isPremiumCustomer, Integer itemCount) {
        Double discount = 0.0;
        
        // BUG: Logic error - condition should use && not ||
        if (subtotal > 100 || itemCount > 5) {
            discount = subtotal * 0.10; // 10% discount
        }
        
        // BUG: Premium customer discount is added incorrectly
        // Should be: if (isPremiumCustomer) discount += subtotal * 0.05;
        if (isPremiumCustomer && subtotal > 50) {
            discount = subtotal * 0.05; // BUG: Replaces instead of adds
        }
        
        return discount;
    }
    
    // BUG 5: Bulk order discount has wrong threshold and calculation
    public Double calculateBulkDiscount(Integer totalQuantity, Double subtotal) {
        // BUG: Threshold should be 20, not 10
        if (totalQuantity > 10) {
            // BUG: Should apply 8% not 12% for bulk
            return subtotal * 0.12;
        }
        return 0.0;
    }
    
    // BUG 6: Free shipping threshold is incorrect
    public Boolean isFreeShipping(Double subtotal, Integer itemCount) {
        // BUG: Should be >= not > for consistency
        return subtotal > 200 && itemCount > 3;
    }
}

