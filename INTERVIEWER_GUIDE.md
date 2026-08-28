# SE2 Debugging Challenge - Interviewer Guide

## Overview

This advanced debugging exercise tests a Software Engineer 2 candidate's ability to:
- Understand and debug complex, multi-service systems
- Identify and fix concurrency issues
- Understand transactional consistency
- Work with integration testing
- Debug interconnected business logic

## Test Execution

```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2
mvn clean test
```

### Expected Results (With Bugs)
- Tests: ~19
- Failures: 11-13
- Errors: 0

### Expected Results (After Fixes)
- Tests: ~19
- Failures: 0
- Errors: 0

## Detailed Bug Guide & Solutions

### Bug 1: Race Condition in Inventory Reservation

**File:** `InventoryService.java` - `reserveInventory()` method

**Current Buggy Code:**
```java
public boolean reserveInventory(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        
        // RACE CONDITION: Check-then-act without atomicity
        if (inventory.getAvailableQuantity() >= quantity) {
            Integer newReserved = inventory.getQuantityReserved() + quantity;
            inventory.setQuantityReserved(newReserved);
            inventoryRepository.save(inventory);
            return true;
        }
    }
    return false;
}
```

**Issues:**
1. No database-level locking
2. Multiple threads can pass the if check before any update
3. Lost update problem possible
4. Not transactional

**Fix:**
```java
@Transactional(isolation = Isolation.PESSIMISTIC_WRITE)
public boolean reserveInventory(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        
        if (inventory.getAvailableQuantity() >= quantity) {
            Integer newReserved = inventory.getQuantityReserved() + quantity;
            inventory.setQuantityReserved(newReserved);
            inventoryRepository.save(inventory);
            return true;
        }
    }
    return false;
}
```

**Evaluation Points:**
- Does candidate understand race conditions?
- Are they aware of `@Transactional`?
- Do they suggest locking strategies?
- Consider if they mention synchronized or other concurrency control?

**Related Tests:**
- `testInventoryReservationSuccess()`

---

### Bug 2: Incorrect Inventory Deduction Logic

**File:** `InventoryService.java` - `releaseReservation()` method

**Current Buggy Code:**
```java
public void releaseReservation(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        // BUG: Should decrease reserved, not available
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        inventoryRepository.save(inventory);
    }
}
```

**Issues:**
- Decreases wrong field
- Should operate on `quantityReserved`, not `quantityAvailable`
- Logic is inverted

**Fix:**
```java
public void releaseReservation(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        Integer newReserved = Math.max(0, inventory.getQuantityReserved() - quantity);
        inventory.setQuantityReserved(newReserved);
        inventoryRepository.save(inventory);
    }
}
```

**Evaluation Points:**
- Can they trace inventory state changes?
- Do they understand reservation semantics?
- Do they consider edge cases (negative quantities)?

**Related Tests:**
- `testInventoryReleaseReservationLogic()`

---

### Bug 3: Wrong Confirmation Logic

**File:** `InventoryService.java` - `confirmInventory()` method

**Current Buggy Code:**
```java
public void confirmInventory(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        Integer reserved = inventory.getQuantityReserved();
        Integer available = inventory.getQuantityAvailable();
        
        // BUG: Should check if reserved >= quantity, not available
        if (available >= quantity) {
            inventory.setQuantityAvailable(available - quantity);
            inventory.setQuantityReserved(Math.max(0, reserved - quantity));
            inventoryRepository.save(inventory);
        }
    }
}
```

**Issues:**
- Logic checks wrong condition
- Should validate against reserved, not available
- Confirmation should only deduct from available if reservation exists

**Fix:**
```java
public void confirmInventory(Product product, Integer quantity) {
    Optional<Inventory> optionalInventory = inventoryRepository.findByProduct(product);
    
    if (optionalInventory.isPresent()) {
        Inventory inventory = optionalInventory.get();
        Integer reserved = inventory.getQuantityReserved();
        Integer available = inventory.getQuantityAvailable();
        
        // Correct: Check if reserved >= quantity
        if (reserved >= quantity) {
            // Actually deduct from available (convert reserved to sold)
            Integer newAvailable = Math.max(0, available - quantity);
            Integer newReserved = Math.max(0, reserved - quantity);
            
            inventory.setQuantityAvailable(newAvailable);
            inventory.setQuantityReserved(newReserved);
            inventoryRepository.save(inventory);
        }
    }
}
```

**Evaluation Points:**
- Do they understand difference between available and reserved?
- Can they reason about inventory state transitions?
- Do they handle edge cases?

**Related Tests:**
- `testInventoryConfirmationLogic()`

---

### Bug 4: Premium Discount Replacement

**File:** `DiscountService.java` - `calculateDiscount()` method

**Current Buggy Code:**
```java
public Double calculateDiscount(Double subtotal, Boolean isPremiumCustomer, Integer itemCount) {
    Double discount = 0.0;
    
    if (subtotal > 100 || itemCount > 5) {
        discount = subtotal * 0.10;
    }
    
    // BUG: Replaces instead of adds
    if (isPremiumCustomer && subtotal > 50) {
        discount = subtotal * 0.05; // This overwrites the bulk discount!
    }
    
    return discount;
}
```

**Issues:**
- Uses assignment `=` instead of addition `+=`
- Premium discount should stack with other discounts
- Premium customer gets less total discount

**Example:**
- Subtotal: $150, 6 items, Premium customer
- Expected: 10% (bulk) + 5% (premium) = $22.50
- Actual: 5% (premium, overwrites bulk) = $7.50

**Fix:**
```java
public Double calculateDiscount(Double subtotal, Boolean isPremiumCustomer, Integer itemCount) {
    Double discount = 0.0;
    
    if (subtotal > 100 && itemCount > 5) {  // Also fix Bug 5: change || to &&
        discount = subtotal * 0.10;
    }
    
    // Add premium discount instead of replacing
    if (isPremiumCustomer && subtotal > 50) {
        discount += subtotal * 0.05;  // Now stacks correctly
    }
    
    return discount;
}
```

**Evaluation Points:**
- Do they spot the assignment vs addition issue?
- Do they understand discount stacking business logic?
- Can they trace through examples to verify fix?

**Related Tests:**
- `testDiscountCalculationForPremiumCustomer()`
- `testPremiumCustomerDiscountCalculation()`

---

### Bug 5: Wrong Logical Operator

**File:** `DiscountService.java` - `calculateDiscount()` method

**Current Buggy Code:**
```java
if (subtotal > 100 || itemCount > 5) {  // BUG: Should be &&
    discount = subtotal * 0.10;
}
```

**Issues:**
- Uses OR (`||`) instead of AND (`&&`)
- Discount applies if EITHER condition is true
- Should apply only if BOTH conditions are true

**Example:**
- Order 2 items for $50 → 0% discount (neither condition)
- Order 2 items for $150 → 10% discount (only subtotal > 100) ← BUG: Should be 0%
- Order 10 items for $50 → 10% discount (only itemCount > 5) ← BUG: Should be 0%
- Order 10 items for $150 → 10% discount (both) ✓

**Fix:**
```java
if (subtotal > 100 && itemCount > 5) {  // Changed || to &&
    discount = subtotal * 0.10;
}
```

**Evaluation Points:**
- Do they carefully read logical operators?
- Can they identify semantic vs syntactic errors?
- Do they think about business rules?

**Related Tests:**
- `testDiscountCalculationForPremiumCustomer()`
- `testDiscountCalculationWithLargeOrder()`

---

### Bug 6: Incorrect Free Shipping Threshold

**File:** `DiscountService.java` - `isFreeShipping()` method

**Current Buggy Code:**
```java
public Boolean isFreeShipping(Double subtotal, Integer itemCount) {
    // BUG: Should be >= not >
    return subtotal > 200 && itemCount > 3;
}
```

**Issues:**
- Uses strict greater-than `>` instead of `>=`
- Orders at exactly $200 don't get free shipping
- Inconsistent boundary condition

**Example:**
- $199.99, 4 items → No free shipping ✓
- $200.00, 4 items → No free shipping ✗ (Bug)
- $200.01, 4 items → Free shipping ✓

**Fix:**
```java
public Boolean isFreeShipping(Double subtotal, Integer itemCount) {
    return subtotal >= 200 && itemCount > 3;  // Changed > to >=
}
```

**Evaluation Points:**
- Do they consider boundary conditions?
- Do they think about off-by-one errors?
- Do they verify with examples?

**Related Tests:**
- `testFreeShippingThreshold()`

---

### Bug 7: Missing Minimum Order Quantity Validation

**File:** `OrderService.java` - `createOrder()` method

**Current Buggy Code:**
```java
for (OrderLineItem lineItem : lineItems) {
    Optional<Product> optionalProduct = productRepository.findById(lineItem.getProductId());
    
    if (optionalProduct.isPresent()) {
        Product product = optionalProduct.get();
        Integer quantity = lineItem.getQuantity();
        
        // BUG 7: No validation for minimum order quantity
        // Should check: if (quantity < product.getMinOrderQuantity()) throw exception;
        
        boolean reserved = inventoryService.reserveInventory(product, quantity);
        // ... rest of code
    }
}
```

**Issues:**
- Product has minimum order quantity requirement
- Customer can order less than minimum
- Business rule violated

**Example:**
- Mouse has MOQ=2
- Customer orders 1 Mouse → Violation (but allowed)
- Customer orders 2 Mice → OK

**Fix:**
```java
for (OrderLineItem lineItem : lineItems) {
    Optional<Product> optionalProduct = productRepository.findById(lineItem.getProductId());
    
    if (optionalProduct.isPresent()) {
        Product product = optionalProduct.get();
        Integer quantity = lineItem.getQuantity();
        
        // Add validation
        if (quantity < product.getMinOrderQuantity()) {
            throw new IllegalArgumentException(
                String.format("Minimum order quantity for %s is %d, but ordered %d",
                    product.getName(), product.getMinOrderQuantity(), quantity));
        }
        
        boolean reserved = inventoryService.reserveInventory(product, quantity);
        // ... rest of code
    }
}
```

**Evaluation Points:**
- Do they identify missing validation?
- Do they add proper error handling?
- Do they use meaningful error messages?
- Do they validate early (fail-fast)?

**Related Tests:**
- `testMinimumOrderQuantityValidation()`

---

### Bug 8: Ignored Inventory Reservation Failure

**File:** `OrderService.java` - `createOrder()` method

**Current Buggy Code:**
```java
// BUG 8: Return value completely ignored
boolean reserved = inventoryService.reserveInventory(product, quantity);
// Code continues regardless of success or failure!

OrderItem item = new OrderItem(order, product, quantity, product.getPrice());
order.getItems().add(item);
```

**Issues:**
- Method returns success/failure but result is ignored
- Order created even if inventory unavailable
- No error handling or exception thrown
- Inventory and order state get out of sync

**Example:**
- Order 20 Keyboards (only 8 available)
- Reservation fails (returns false)
- Order is still created and saved
- Later, order confirms but inventory doesn't exist

**Fix:**
```java
boolean reserved = inventoryService.reserveInventory(product, quantity);

// Add check for reservation failure
if (!reserved) {
    throw new InsufficientInventoryException(
        String.format("Insufficient inventory for product %s. Requested: %d",
            product.getName(), quantity));
}

OrderItem item = new OrderItem(order, product, quantity, product.getPrice());
order.getItems().add(item);
```

**Evaluation Points:**
- Do they understand contract of called methods?
- Do they add proper error handling?
- Do they consider state consistency?
- Do they create appropriate exceptions?

**Related Tests:**
- `testInsufficientInventoryForOrder()`

---

### Bug 9: Wrong Method in Order Cancellation

**File:** `OrderService.java` - `cancelOrder()` method

**Current Buggy Code:**
```java
public void cancelOrder(Long orderId) {
    Optional<Order> optionalOrder = orderRepository.findById(orderId);
    
    if (optionalOrder.isPresent()) {
        Order order = optionalOrder.get();
        
        for (OrderItem item : order.getItems()) {
            // BUG 9: Calls wrong method!
            // Should call releaseReservation(), not confirmInventory()
            inventoryService.confirmInventory(item.getProduct(), item.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
}
```

**Issues:**
- Method names are similar but have opposite meanings
- `confirmInventory()` deducts from available (converts reserved to sold)
- `releaseReservation()` should restore reserved back to available
- Wrong method corrupts inventory

**Example:**
- Create order: Reserve 2 Keyboards (reserved=2, available=8)
- Cancel order: Calls confirmInventory (deducts from available)
- Result: reserved=2, available=6 ✗ (inventory lost!)
- Expected: reserved=0, available=8 ✓

**Fix:**
```java
public void cancelOrder(Long orderId) {
    Optional<Order> optionalOrder = orderRepository.findById(orderId);
    
    if (optionalOrder.isPresent()) {
        Order order = optionalOrder.get();
        
        // Add status check - can't cancel completed orders
        if ("COMPLETED".equals(order.getStatus())) {
            throw new IllegalStateException("Cannot cancel completed orders");
        }
        
        for (OrderItem item : order.getItems()) {
            // Fix: Call correct method
            inventoryService.releaseReservation(item.getProduct(), item.getQuantity());
        }
        
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
}
```

**Evaluation Points:**
- Do they trace method behavior?
- Do they understand method purpose vs name?
- Do they do state verification (test before/after)?
- Do they add status validation?

**Related Tests:**
- `testOrderCancellation()`

---

### Bug 10: Missing Order Status Update

**File:** `OrderService.java` - `confirmOrder()` method

**Current Buggy Code:**
```java
public void confirmOrder(Long orderId) {
    Optional<Order> optionalOrder = orderRepository.findById(orderId);
    
    if (optionalOrder.isPresent()) {
        Order order = optionalOrder.get();
        
        for (OrderItem item : order.getItems()) {
            inventoryService.confirmInventory(item.getProduct(), item.getQuantity());
        }
        
        // BUG 10: Doesn't update status!
        // Should be: order.setStatus("PROCESSING");
        orderRepository.save(order);
    }
}
```

**Issues:**
- Method processes order but doesn't change status
- Order remains "PENDING" even after confirmation
- Violates state consistency
- Leads to confusion about order state

**Workflow:**
- Create order → Status: PENDING ✓
- Confirm order → Status: Still PENDING ✗ (Bug)
- Should be → Status: PROCESSING ✓

**Fix:**
```java
public void confirmOrder(Long orderId) {
    Optional<Order> optionalOrder = orderRepository.findById(orderId);
    
    if (optionalOrder.isPresent()) {
        Order order = optionalOrder.get();
        
        // Add status validation
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Only PENDING orders can be confirmed");
        }
        
        for (OrderItem item : order.getItems()) {
            inventoryService.confirmInventory(item.getProduct(), item.getQuantity());
        }
        
        // Add status update
        order.setStatus("PROCESSING");
        orderRepository.save(order);
    }
}
```

**Evaluation Points:**
- Do they notice missing code?
- Do they understand order workflows?
- Do they add idempotency checks?
- Do they maintain state consistency?

**Related Tests:**
- `testOrderConfirmationStatus()`

---

## Interview Techniques

### Question Progression

**Easy (Warm-up):**
- "What does the test `testInventoryReservationSuccess` expect?"
- "Why would an order be created without inventory?"

**Medium (Tracing):**
- "Trace the flow when an order is cancelled."
- "Explain what reserved vs available inventory means."

**Hard (Analysis):**
- "What could go wrong with concurrent order creation?"
- "Why might premium customer discounts be wrong?"
- "Design a fix that prevents all these issues."

**Expert (Architecture):**
- "How would you refactor to prevent state inconsistencies?"
- "What patterns would help catch these bugs earlier?"
- "How would you make this system production-ready?"

### Observation Points

1. **Debugging Methodology**
   - Do they run tests first?
   - Do they read test names and expectations?
   - Do they trace through code systematically?
   - Do they create hypotheses before testing?

2. **Understanding of Concurrency**
   - Do they identify race conditions?
   - Are they aware of `@Transactional`?
   - Do they consider testing concurrency?
   - Do they understand locking strategies?

3. **Business Logic Comprehension**
   - Do they understand discount rules?
   - Do they verify calculations with examples?
   - Can they trace multi-service flows?
   - Do they consider edge cases?

4. **Testing and Verification**
   - How do they verify their fixes?
   - Do they re-run tests?
   - Do they consider regression?
   - Do they add tests for fixes?

5. **Communication**
   - Can they explain the bugs clearly?
   - Do they ask clarifying questions?
   - Do they discuss trade-offs?
   - Can they present solutions?

## Evaluation Rubric

### Outstanding (9-10/10 bugs)
- All bugs fixed correctly
- Adds proper error handling
- Considers edge cases
- Demonstrates understanding of concurrency
- Code quality improvements
- Minimal changes, maximum impact

### Strong (7-8/10 bugs)
- Most critical bugs fixed
- Good debugging approach
- Handles main scenarios
- May miss some edge cases
- Good code quality

### Competent (5-6/10 bugs)
- Fixes simpler bugs well
- Struggles with complex logic
- May miss concurrency issues
- Requires guidance for some bugs
- Acceptable code quality

### Developing (3-4/10 bugs)
- Fixes obvious bugs
- Misses interconnected issues
- Limited understanding of patterns
- Needs significant guidance
- Code quality concerns

### Needs Development (<3/10)
- Few bugs identified
- Poor debugging approach
- Fundamental concept gaps
- Excessive guidance required

## Follow-up Challenges

If candidate finishes early or fixes all bugs quickly:

1. **Add Validation Layer**
   - Implement Bean Validation annotations
   - Create custom validators
   - Add API input validation

2. **Implement Transaction Management**
   - Add `@Transactional` annotations
   - Explain isolation levels
   - Discuss rollback behavior

3. **Optimize Performance**
   - Add database indexes
   - Implement caching
   - Optimize queries with joins

4. **Implement Audit Logging**
   - Track order modifications
   - Log inventory changes
   - Create audit trail

5. **Design REST API**
   - Create @RestController
   - Design DTOs
   - Handle error responses

6. **Enhance Error Handling**
   - Create custom exceptions
   - Add global exception handler
   - Return meaningful error messages

## Talking Points Post-Interview

- "Great debugging methodology - you traced through the entire flow."
- "You correctly identified the concurrency issue - that's critical for production systems."
- "Your understanding of inventory state management was excellent."
- "Consider how you'd prevent these issues in code review."
- "How would you add tests to catch this class of bugs?"

---

**Interview Duration:** 45-90 minutes depending on candidate level
**Ideal Time:** 60 minutes for SE2 level
**Success Criteria:** All 10 bugs fixed with good understanding shown

