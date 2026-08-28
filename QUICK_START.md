# SE2 Order Management System - Quick Start Guide

## Assignment Overview

This is a **Software Engineer 2 level** debugging challenge featuring an e-commerce Order Management System with **10 intentional bugs** across multiple service layers.

**Difficulty Level:** Advanced  
**Expected Time:** 45-90 minutes  
**Tests:** 15 integration tests  
**Starting Failures:** 6-8 failures

## Project Location

```
/Users/amartyasurve/Desktop/learn/DEV/dev-se2
```

## Quick Start

### 1. Navigate to Project
```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2
```

### 2. Run Tests to See Failures
```bash
mvn clean test
```

### 3. Expected Output
```
Tests run: 15
Failures: 6
Errors: 0
Skipped: 0
```

### 4. Read Documentation
- **README.md** - Business domain and bugs overview
- **INTERVIEWER_GUIDE.md** - Detailed solutions and evaluation rubric

## Key Differences from SE1 Assignment

| Aspect | SE1 Challenge | SE2 Challenge |
|--------|--------------|---------------|
| Complexity | Simple math errors | Complex business logic |
| Services | Single service | Multiple interdependent services |
| Bugs | Obvious and isolated | Subtle and interconnected |
| Concurrency | Not tested | Race conditions included |
| State Management | Simple | Complex (inventory + order states) |
| Testing | Unit-like | Full integration tests |
| Time | 20-30 min | 45-90 min |

## The 10 Bugs

### Service Layer Bugs

**InventoryService.java (Bugs 1-3):**
1. ✗ Race condition in reservation (no locking)
2. ✗ Wrong field modified in release reservation
3. ✗ Wrong condition in confirmation logic

**DiscountService.java (Bugs 4-6):**
4. ✗ Premium discount replaces bulk discount
5. ✗ Wrong operator in discount condition (|| instead of &&)
6. ✗ Wrong threshold for free shipping (> instead of >=)

**OrderService.java (Bugs 7-10):**
7. ✗ Missing minimum order quantity validation
8. ✗ Ignored inventory reservation failure 
9. ✗ Wrong method called in order cancellation
10. ✗ Missing order status update after confirmation

## Failure Summary

```
[ERROR] Failures: 
[ERROR]   testBulkDiscountThreshold - Discount applies too early (BUG #5)
[ERROR]   testDiscountCalculationForPremiumCustomer - Discount replacement (BUG #4)
[ERROR]   testFreeShippingThreshold - Off-by-one in threshold (BUG #6)
[ERROR]   testInventoryReleaseReservationLogic - Wrong field modified (BUG #2)
[ERROR]   testOrderConfirmationStatus - Status not updated (BUG #10)
[ERROR]   testPremiumCustomerDiscountCalculation - Discount stacking (BUG #4 & #5)
```

## Debugging Workflow

1. **Understand the Domain**
   - Read entity relationships
   - Study order flow (create → reserve → confirm → complete/cancel)
   - Understand inventory model (available vs reserved)

2. **Analyze Failures**
   - Note expected vs actual values
   - Group failures by service
   - Identify patterns

3. **Trace the Code**
   - Follow test to service method
   - Trace through business logic
   - Look for obvious errors vs subtle logic issues

4. **Fix Strategically**
   - Start with isolated bugs (Bugs 1-6)
   - Then fix interconnected bugs (Bugs 7-10)
   - Verify no regressions

5. **Test Thoroughly**
   - Re-run all tests after each fix
   - Ensure fixes don't break other tests
   - Consider edge cases

## Files to Examine

**Source Files (to fix):**
- `src/main/java/com/ecommerce/service/InventoryService.java`
- `src/main/java/com/ecommerce/service/DiscountService.java`
- `src/main/java/com/ecommerce/service/OrderService.java`

**Entity/Infrastructure (reference only - don't modify):**
- `src/main/java/com/ecommerce/entity/` - Domain entities
- `src/main/java/com/ecommerce/repository/` - Data access

**Tests (reference only - don't modify):**
- `src/test/java/com/ecommerce/service/OrderServiceIntegrationTest.java`

## Testing Tips

### Run All Tests
```bash
mvn clean test
```

### Run Specific Test Method
```bash
mvn clean test -Dtest=OrderServiceIntegrationTest#testDiscountCalculationForPremiumCustomer
```

### Run with Debugging Info
```bash
mvn clean test -X 2>&1 | head -200
```

### View Test Report
```bash
cat target/surefire-reports/OrderServiceIntegrationTest.txt
```

## Success Criteria

### All Tests Pass
```
Tests run: 15
Failures: 0
Errors: 0
Skipped: 0
```

### Code Quality
- Minimal changes needed
- No new bugs introduced
- Fixes address root causes
- Proper error handling added

### Understanding Demonstrated
- Can explain each bug
- Understands the interconnections
- Knows why fixes work
- Considers edge cases

## Key Concepts Tested

- ✓ Spring Boot architecture (@Service, @Transactional, repositories)
- ✓ Transactional consistency and isolation
- ✓ Race conditions and concurrency issues
- ✓ State management across services
- ✓ Complex business logic (discounts, inventory)
- ✓ Integration testing approaches
- ✓ Error handling and validation
- ✓ Data consistency concerns
- ✓ Multi-service workflows
- ✓ Off-by-one and logical errors

## Common Pitfalls to Avoid

1. ❌ Fixing one bug without testing all interconnections
2. ❌ Missing the state consistency issues (#9, #10)
3. ❌ Not understanding reservation vs confirmed inventory
4. ❌ Overlooking the discount logic complexity
5. ❌ Ignoring error handling requirements
6. ❌ Not considering concurrency issues
7. ❌ Making unnecessary changes to tests or entities

## Interview Discussion

Potential follow-up questions:

1. "Walk me through the order processing flow."
2. "Explain the race condition and how you'd fix it."
3. "Why does cancellation use the wrong method?"
4. "How would you prevent these bugs in code review?"
5. "What testing would you add to catch these issues?"
6. "How would you design this for high concurrency?"
7. "What architectural improvements would you suggest?"

## After All Bugs Are Fixed

1. **Add Validation Annotations**
   - Use `@NotNull`, `@Positive`, etc.

2. **Implement REST API**
   - Create controller endpoints
   - Add @ExceptionHandler for errors

3. **Optimize Performance**
   - Add database indexes
   - Implement query optimization
   - Consider caching strategy

4. **Enhance Error Handling**
   - Create custom exceptions
   - Add global exception handler
   - Return proper HTTP status codes

5. **Improve Testing**
   - Add concurrency stress tests
   - Test edge cases more thoroughly
   - Add performance benchmarks

---

**Good luck! This is a solid SE2 level challenge.** 🎯

Remember:
- Read errors carefully
- Trace through entire flows
- Verify fixes work correctly
- Consider interconnections
- Think about edge cases

