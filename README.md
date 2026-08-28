# Order Management System - SE2 Level Debugging Challenge

This is an advanced Spring Boot e-commerce order management application designed for **Software Engineer 2 level** interview candidates. The system contains **10 intentional bugs** spanning multiple service layers, requiring deep understanding of:

- Spring Boot architecture and best practices
- Transactional consistency and race conditions
- Business logic and state management
- Data persistence and relationships
- Integration testing
- Complex discount and inventory logic
- Order processing workflows

## Project Structure

```
src/
├── main/
│   ├── java/com/ecommerce/
│   │   ├── OrderManagementApplication.java
│   │   ├── entity/
│   │   │   ├── Product.java
│   │   │   ├── Inventory.java
│   │   │   ├── Order.java
│   │   │   └── OrderItem.java
│   │   ├── repository/
│   │   │   ├── ProductRepository.java
│   │   │   ├── InventoryRepository.java
│   │   │   └── OrderRepository.java
│   │   └── service/
│   │       ├── InventoryService.java (Contains Bugs 1-3)
│   │       ├── DiscountService.java  (Contains Bugs 4-6)
│   │       └── OrderService.java     (Contains Bugs 7-10)
│   └── resources/
│       └── application.yaml
└── test/
    ├── java/com/ecommerce/
    │   └── service/OrderServiceIntegrationTest.java
    └── resources/
        └── application-test.yaml
```

## Business Domain

### Product
- Products with SKU, name, price, and minimum order quantity
- Example: Laptop (MOQ: 1), Mouse (MOQ: 2), Keyboard (MOQ: 1)

### Inventory
- Tracks available and reserved quantities per product
- Prevents overselling with reservation system

### Order
- Customer orders containing multiple items
- Supports premium customer discounts
- Order status: PENDING → PROCESSING → COMPLETED or CANCELLED

### Order Processing Flow
1. Create order with line items
2. Validate minimum order quantities
3. Reserve inventory
4. Calculate discounts
5. Confirm inventory
6. Update order status

## Bugs to Find and Fix

### Bug 1: Race Condition in Inventory Reservation (InventoryService.java)
**Severity:** Critical  
**Category:** Concurrency
- **Issue:** `reserveInventory()` method has a check-then-act race condition
- **Problem:** Multiple threads can check availability simultaneously and all reserve the same inventory
- **Location:** Method lacks proper transaction management and pessimistic locking
- **Impact:** Inventory can be oversold in high-concurrency scenarios

### Bug 2: Incorrect Inventory Deduction (InventoryService.java)
**Severity:** High  
**Category:** State Management
- **Issue:** `releaseReservation()` decreases wrong quantity
- **Problem:** Should decrease `quantityReserved`, but decreases `quantityAvailable`
- **Location:** Line incorrectly modifies available instead of reserved
- **Impact:** Inventory becomes inconsistent after cancellation

### Bug 3: Wrong Confirmation Logic (InventoryService.java)
**Severity:** High  
**Category:** Business Logic
- **Issue:** `confirmInventory()` checks wrong condition
- **Problem:** Checks `available >= quantity` instead of `reserved >= quantity`
- **Location:** Condition in if statement
- **Impact:** May confirm inventory that wasn't actually reserved

### Bug 4: Premium Discount Replacement (DiscountService.java)
**Severity:** High  
**Category:** Business Logic
- **Issue:** Premium customer discount replaces bulk discount instead of stacking
- **Problem:** `discount = subtotal * 0.05` overwrites previous calculation
- **Location:** Premium customer block (lines ~15-18)
- **Impact:** Premium customers get less discount than intended

### Bug 5: Wrong Logical Operator (DiscountService.java)
**Severity:** Medium  
**Category:** Business Logic
- **Issue:** Discount condition uses OR instead of AND
- **Problem:** `if (subtotal > 100 || itemCount > 5)` should be `&&`
- **Location:** First discount calculation (line ~11)
- **Impact:** Discounts apply too liberally

### Bug 6: Incorrect Free Shipping Threshold (DiscountService.java)
**Severity:** Low  
**Category:** Business Logic
- **Issue:** Uses strict greater-than instead of greater-than-or-equal
- **Problem:** `subtotal > 200` should be `>=` for consistency
- **Location:** `isFreeShipping()` method
- **Impact:** Orders at exactly $200 don't get free shipping

### Bug 7: Missing Minimum Order Quantity Validation (OrderService.java)
**Severity:** Critical  
**Category:** Validation
- **Issue:** No validation for product's minimum order quantity
- **Problem:** Customer can order 1 unit of Mouse (MOQ: 2)
- **Location:** In `createOrder()` no check before creating OrderItem
- **Impact:** Violates business rules

### Bug 8: Ignored Inventory Reservation Failure (OrderService.java)
**Severity:** Critical  
**Category:** Error Handling
- **Issue:** `inventoryService.reserveInventory()` return value is ignored
- **Problem:** No exception thrown or checked when reservation fails
- **Location:** After inventory reservation call
- **Impact:** Order created even though inventory isn't available

### Bug 9: Wrong Method in Order Cancellation (OrderService.java)
**Severity:** Critical  
**Category:** State Management
- **Issue:** `cancelOrder()` calls `confirmInventory()` instead of `releaseReservation()`
- **Problem:** Wrong method leaves inventory in bad state
- **Location:** Loop in `cancelOrder()` method
- **Impact:** Cancellation corrupts inventory

### Bug 10: Missing Order Status Update (OrderService.java)
**Severity:** High  
**Category:** State Management
- **Issue:** `confirmOrder()` doesn't update order status
- **Problem:** Order remains PENDING after confirmation
- **Location:** No `order.setStatus("PROCESSING")` call
- **Impact:** Orders stuck in wrong status

## Running Tests

### Prerequisites
- Java 17+
- Maven 3.6+

### Run All Tests
```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2
mvn clean test
```

### Run Specific Test
```bash
mvn clean test -Dtest=OrderServiceIntegrationTest
```

### Run with Verbose Output
```bash
mvn clean test -X
```

## Expected Test Results (With Bugs)

```
Tests run: 19
Failures: ~11-13
Errors: 0
Skipped: 0
```

## Key Testing Areas

The test suite covers:

1. **Discount Calculations**
   - Bulk discounts
   - Premium customer discounts
   - Discount stacking
   - Free shipping eligibility

2. **Inventory Management**
   - Reservation logic
   - Release logic
   - Confirmation logic
   - Availability calculations

3. **Order Processing**
   - Order creation
   - Minimum quantity validation
   - Inventory reservation failure handling
   - Order cancellation
   - Order confirmation status

4. **Edge Cases**
   - Orders at discount thresholds
   - Premium customer combinations
   - Insufficient inventory scenarios
   - Multiple item orders

## Debugging Strategy for Candidates

### Step 1: Understand the Domain
- Read entity classes to understand relationships
- Review repository interfaces
- Study the order processing workflow

### Step 2: Run Tests
```bash
mvn clean test
```
- Analyze failure messages
- Note which services are involved
- Group failures by functionality

### Step 3: Trace Test to Source Code
- Open test method mentioned in failure
- Understand what it's testing
- Examine source code being tested
- Compare expected vs. actual values

### Step 4: Identify Bug Patterns
- Look for race conditions
- Check state management logic
- Verify calculations
- Review error handling
- Examine status transitions

### Step 5: Fix and Verify
- Apply fix to service layer
- Run related tests
- Verify no new failures
- Check business logic consistency

### Step 6: Consider Cross-Service Impact
- When fixing one bug, check if it affects others
- Ensure inventory and order states align
- Validate discount and total calculations

## Evaluation Criteria for SE2 Level

### Exceptional (10/10 bugs fixed)
- All tests pass
- Fixes are minimal and targeted
- Good understanding of concurrency issues
- Proper error handling added
- No regressions introduced

### Strong (8-9/10 bugs fixed)
- Most tests pass
- Good debugging approach
- Handles most edge cases
- Minor issues remain

### Competent (6-7/10 bugs fixed)
- Shows solid debugging skills
- Gets most business logic correct
- May miss concurrency issues

### Needs Improvement (<6/10)
- Struggles with complex bugs
- Missing key business logic fixes
- Incomplete error handling

## Time Expectations

| Skill Level | Expected Time |
|-----------|---------------|
| Senior Engineer | 30-40 minutes |
| SE2/Advanced | 40-60 minutes |
| SE1/Junior | 60-90 minutes |

## Interview Discussion Points

1. "Explain the inventory reservation system and its potential issues."
2. "Why is the discount calculation failing for premium customers?"
3. "What concurrency issues do you see in the code?"
4. "How would you prevent order confirmation without proper inventory?"
5. "Describe the order processing flow and where it breaks."
6. "What testing strategies would you add to catch these bugs?"
7. "How would you refactor the service layer for better maintainability?"

## Learning Objectives

By completing this exercise, candidates will demonstrate:

- Deep understanding of Spring Boot architecture
- Knowledge of transaction management and concurrency
- Complex business logic debugging
- State management across services
- Integration testing skills
- Problem-solving approach with multiple interdependencies
- Ability to trace issues across service layers

## Files to Modify

Candidates should only modify files in `src/main/java/com/ecommerce/service/`:
- `InventoryService.java`
- `DiscountService.java`
- `OrderService.java`

Do NOT modify:
- Entity classes
- Repository classes
- Test cases
- Configuration files

## Additional Challenges (After Fixing All Bugs)

1. Add transaction management with `@Transactional`
2. Implement pessimistic locking for inventory
3. Add custom exception classes
4. Create API controller layer
5. Add validation using Bean Validation
6. Implement audit logging
7. Add caching strategy
8. Create complex discount rules engine

---

**Good luck! Remember: Complex bugs often span multiple layers. Trace carefully through the entire flow.** 🎯

