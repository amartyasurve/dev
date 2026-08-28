package com.ecommerce.service;

import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InventoryService inventoryService;
    
    @Autowired
    private DiscountService discountService;
    
    // BUG 7: Minimum order quantity validation is missing
    public Order createOrder(String customerId, List<OrderLineItem> lineItems, Boolean isPremiumCustomer) {
        Order order = new Order(customerId, isPremiumCustomer);
        
        Double subtotal = 0.0;
        Integer totalQuantity = 0;
        
        for (OrderLineItem lineItem : lineItems) {
            Optional<Product> optionalProduct = productRepository.findById(lineItem.getProductId());
            
            if (optionalProduct.isPresent()) {
                Product product = optionalProduct.get();
                Integer quantity = lineItem.getQuantity();
                
                // BUG 7: No validation for minimum order quantity
                // Should check: if (quantity < product.getMinOrderQuantity()) throw exception;
                
                // BUG 8: Inventory reservation doesn't check success
                boolean reserved = inventoryService.reserveInventory(product, quantity);
                // BUG: Code continues even if reservation fails - should handle failure
                
                OrderItem item = new OrderItem(order, product, quantity, product.getPrice());
                order.getItems().add(item);
                
                subtotal += item.getLineTotal();
                totalQuantity += quantity;
            }
        }
        
        // Calculate discount
        Double discount = discountService.calculateDiscount(subtotal, isPremiumCustomer, totalQuantity);
        Double finalTotal = subtotal - discount;
        
        order.setTotalAmount(finalTotal);
        order.setDiscountAmount(discount);
        order.setStatus("PENDING");
        
        return orderRepository.save(order);
    }
    
    // BUG 9: Order cancellation has incomplete logic
    public void cancelOrder(Long orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            
            // BUG: Doesn't check if order can be cancelled (e.g., COMPLETED orders shouldn't cancel)
            for (OrderItem item : order.getItems()) {
                // BUG: Using wrong method - should call releaseReservation, not confirmInventory
                inventoryService.confirmInventory(item.getProduct(), item.getQuantity());
            }
            
            order.setStatus("CANCELLED");
            orderRepository.save(order);
        }
    }
    
    // BUG 10: Order confirmation has state management issue
    public void confirmOrder(Long orderId) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            
            for (OrderItem item : order.getItems()) {
                inventoryService.confirmInventory(item.getProduct(), item.getQuantity());
            }
            
            // BUG: Doesn't update status, order remains PENDING after confirmation
            // Should be: order.setStatus("PROCESSING");
            orderRepository.save(order);
        }
    }
    
    public List<Order> getCustomerOrders(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatus("PENDING");
    }
    
    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }
}

// DTO Class
class OrderLineItem {
    private Long productId;
    private Integer quantity;
    
    public OrderLineItem(Long productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
}

