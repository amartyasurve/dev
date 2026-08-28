# Debugging Guide for Interviewers

This document provides guidance for interviewers evaluating debugging skills using this Spring Boot application.

## Overview

The application contains 5 intentional bugs in `EmployeeService.java`. This exercise tests a developer's ability to:
1. Read and interpret test failures
2. Locate bugs in source code
3. Understand root causes
4. Apply appropriate fixes

## Test Execution

### Running Tests
```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev
mvn clean test
```

### Expected Initial Output
When tests are run with buggy code, you should see approximately 6-7 test failures (some tests may have multiple assertions failing).

## Bug Details and Solutions

### Bug 1: Bonus Calculation Magnitude Error

**File:** `src/main/java/com/debugging/service/EmployeeService.java`

**Current Code:**
```java
public Double calculateBonus(Long employeeId) {
    Optional<Employee> employee = employeeRepository.findById(employeeId);
    if (employee.isPresent()) {
        return employee.get().getSalary() * 0.01; // BUG: Should be 0.1
    }
    return 0.0;
}
```

**Issue:** 
- Multiplies by 0.01 (1%) instead of 0.1 (10%)
- For a $100,000 salary, returns $1,000 instead of $10,000

**Fix:**
```java
return employee.get().getSalary() * 0.1;
```

**Related Tests:**
- `testCalculateBonusCorrectly()`
- `testBonusCalculationEdgeCase()`

**Evaluation Points:**
- Does the developer notice the decimal place difference?
- Can they trace through the math?
- Do they verify the fix with expected values?

---

### Bug 2: Comparison Operator Error

**File:** `src/main/java/com/debugging/service/EmployeeService.java`

**Current Code:**
```java
public List<Employee> getEmployeesByExperience(Integer minYears) {
    List<Employee> allEmployees = employeeRepository.findAll();
    return allEmployees.stream()
            .filter(e -> e.getYearsOfExperience() > minYears) // BUG: Should be >=
            .collect(Collectors.toList());
}
```

**Issue:**
- Uses `>` (greater than) instead of `>=` (greater than or equal to)
- Excludes employees with exactly the minimum years of experience
- Example: searching for minYears=5 excludes all employees with exactly 5 years

**Fix:**
```java
.filter(e -> e.getYearsOfExperience() >= minYears)
```

**Related Tests:**
- `testGetEmployeesByExperienceInclusiveBoundary()`

**Evaluation Points:**
- Does the developer understand stream filtering?
- Can they identify operator mistakes?
- Do they test boundary conditions?

---

### Bug 3: Off-by-One Arithmetic Error

**File:** `src/main/java/com/debugging/service/EmployeeService.java`

**Current Code:**
```java
public Double applyRaise(Long employeeId, Double raisePercentage) {
    Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);
    if (optionalEmployee.isPresent()) {
        Employee employee = optionalEmployee.get();
        Double currentSalary = employee.getSalary();
        Double newSalary = currentSalary + (currentSalary * raisePercentage / 100);
        employee.setSalary(newSalary - 1); // BUG: Should not subtract 1
        employeeRepository.save(employee);
        return newSalary;
    }
    return 0.0;
}
```

**Issue:**
- Subtracts 1 from the calculated salary unexpectedly
- For a $100,000 salary with 10% raise: 
  - Correct: $110,000
  - Buggy: $109,999 (saved to DB) but returns $110,000
- Inconsistency between returned value and saved value

**Fix:**
```java
employee.setSalary(newSalary); // Remove the "- 1"
```

**Related Tests:**
- `testApplyRaiseCorrectly()`
- `testMultipleRaises()`

**Evaluation Points:**
- Can they spot the arbitrary subtraction?
- Do they notice the inconsistency between return value and saved value?
- Can they verify database state matches expectations?

---

### Bug 4: Incorrect Tax Deduction Calculation

**File:** `src/main/java/com/debugging/service/EmployeeService.java`

**Current Code:**
```java
public Double calculateNetSalary(Long employeeId, Double taxPercentage) {
    Optional<Employee> employee = employeeRepository.findById(employeeId);
    if (employee.isPresent()) {
        Double salary = employee.get().getSalary();
        Double tax = salary * (taxPercentage / 100);
        return salary - tax + 100; // BUG: Should only subtract tax, not add 100
    }
    return 0.0;
}
```

**Issue:**
- Adds 100 to the net salary calculation
- For $100,000 salary with 20% tax:
  - Correct: $100,000 - $20,000 = $80,000
  - Buggy: $100,000 - $20,000 + $100 = $80,100

**Fix:**
```java
return salary - tax;
```

**Related Tests:**
- `testCalculateNetSalaryCorrectly()`

**Evaluation Points:**
- Can they identify the illogical "magic number" 100?
- Do they understand tax calculation logic?
- Can they reason about reasonable salary values?

---

### Bug 5: Null Pointer Exception Risk

**File:** `src/main/java/com/debugging/service/EmployeeService.java`

**Current Code:**
```java
public void promoteEmployee(Long employeeId, Integer additionalYears) {
    Employee employee = employeeRepository.findById(employeeId).orElse(null);
    employee.setYearsOfExperience(employee.getYearsOfExperience() + additionalYears); // BUG: No null check
    employeeRepository.save(employee);
}
```

**Issue:**
- `orElse(null)` can return null if employee not found
- Directly calls methods on potentially null object
- Will throw `NullPointerException` if employee doesn't exist

**Fix:**
```java
public void promoteEmployee(Long employeeId, Integer additionalYears) {
    Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);
    if (optionalEmployee.isPresent()) {
        Employee employee = optionalEmployee.get();
        employee.setYearsOfExperience(employee.getYearsOfExperience() + additionalYears);
        employeeRepository.save(employee);
    }
    // Or use ifPresentOrElse
}
```

**Related Tests:**
- `testPromoteEmployeeWithoutNullPointer()`

**Evaluation Points:**
- Do they understand Optional API?
- Can they identify null pointer risks?
- Do they apply defensive programming?
- Do they use proper null checking patterns?

---

## Evaluation Criteria

### Excellent (5 bugs fixed correctly)
✓ All tests pass
✓ Code changes are minimal and focused
✓ Proper null checking applied
✓ No new bugs introduced

### Good (4 bugs fixed)
✓ Most tests pass
✓ One logical issue remains
✓ Shows good debugging approach

### Fair (2-3 bugs fixed)
✓ Some tests pass
✓ Struggle with specific bug types
✓ Need guidance for certain patterns

### Poor (<2 bugs fixed)
✗ Most tests still failing
✗ Difficulty identifying logical errors
✗ May require learning in specific areas

## Interview Tips

1. **Observe Problem-Solving Approach**
   - Do they run tests first?
   - Do they read test failure messages carefully?
   - Do they trace through logic step-by-step?

2. **Ask Clarifying Questions**
   - "Why did you think this was the bug?"
   - "How would you verify your fix?"
   - "What does this test expect?"

3. **Depth Questions**
   - "Can you explain what Optional does?"
   - "Why is this comparison operator important?"
   - "How would you prevent this type of bug?"

4. **Time Management**
   - Excellent developers should fix most bugs in 20-30 minutes
   - Very good developers: 30-45 minutes
   - Good developers: 45-60 minutes

5. **Follow-up Challenges**
   After bugs are fixed, consider asking:
   - "Add a new feature to update employee bonus structure"
   - "Write additional test cases"
   - "Refactor for better code quality"
   - "Add input validation"

## Common Debugging Patterns Tested

1. **Arithmetic Errors** - Bug #1 (magnitude error)
2. **Logic Errors** - Bug #2 (comparison operator)
3. **Off-by-One Errors** - Bug #3 (arithmetic with unexpected adjustment)
4. **Magic Numbers** - Bug #4 (unexplained constant)
5. **Null Pointer Risks** - Bug #5 (missing null checks)

## Expected Time to Resolution

| Bug | Difficulty | Expected Time |
|-----|-----------|---------------|
| Bug 1 | Easy | 2-3 min |
| Bug 2 | Easy | 2-3 min |
| Bug 3 | Medium | 5-10 min |
| Bug 4 | Easy-Medium | 3-5 min |
| Bug 5 | Medium | 5-10 min |
| **Total** | **Intermediate** | **20-30 min** |


