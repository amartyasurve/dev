# Spring Boot Debugging Exercise

This is a Spring Boot application designed to test and improve debugging skills. The application contains **5 intentional bugs** in the `EmployeeService` class. Your task is to identify and fix these bugs to make all test cases pass.

## Project Structure

```
src/
├── main/
│   ├── java/com/debugging/
│   │   ├── DebugApplication.java       (Main Spring Boot Application)
│   │   ├── entity/Employee.java        (Entity class)
│   │   ├── repository/EmployeeRepository.java (JPA Repository)
│   │   └── service/EmployeeService.java (Contains 5 BUGS)
│   └── resources/
│       └── application.yaml            (Configuration)
└── test/
    ├── java/com/debugging/
    │   └── service/EmployeeServiceTest.java (Test cases)
    └── resources/
        └── application-test.yaml       (Test configuration)
```

## How to Run Tests

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running Tests
```bash
# Run all tests
mvn clean test

# Run specific test class
mvn clean test -Dtest=EmployeeServiceTest

# Run with verbose output
mvn clean test -X
```

## Bugs to Fix

The `EmployeeService` class contains 5 bugs:

### Bug 1: Incorrect Bonus Calculation
**Location:** `calculateBonus()` method
**Issue:** Bonus calculation uses 0.01 (1%) instead of 0.1 (10%)
**Test:** `testCalculateBonusCorrectly()` and `testBonusCalculationEdgeCase()`

### Bug 2: Wrong Comparison Operator
**Location:** `getEmployeesByExperience()` method
**Issue:** Uses `>` instead of `>=`, excluding employees with exact years
**Test:** `testGetEmployeesByExperienceInclusiveBoundary()`

### Bug 3: Off-by-One Error in Raise
**Location:** `applyRaise()` method
**Issue:** Subtracts 1 from the calculated new salary incorrectly
**Test:** `testApplyRaiseCorrectly()` and `testMultipleRaises()`

### Bug 4: Incorrect Net Salary Calculation
**Location:** `calculateNetSalary()` method
**Issue:** Adds 100 to the net salary calculation incorrectly
**Test:** `testCalculateNetSalaryCorrectly()`

### Bug 5: Null Pointer Risk
**Location:** `promoteEmployee()` method
**Issue:** No null check before accessing employee object
**Test:** `testPromoteEmployeeWithoutNullPointer()`

## Debugging Strategy

### Step 1: Run Tests to See Failures
```bash
mvn clean test
```

### Step 2: Analyze Test Failures
- Read the assertion error messages carefully
- They often indicate what the expected vs actual values are
- Use these clues to locate bugs in the service class

### Step 3: Examine the Source Code
- Open `EmployeeService.java`
- Look for methods mentioned in failing tests
- Apply logical thinking to find issues

### Step 4: Fix the Bugs
- Correct the logic errors
- Ensure calculations are accurate
- Add proper null checks

### Step 5: Run Tests Again
- Verify all tests pass
- All 10 test methods should show green checkmarks

## Tips for Debugging

1. **Read Error Messages Carefully** - JUnit provides detailed information about what failed
2. **Trace Through Logic** - Manually calculate what the expected output should be
3. **Use IDE Debugger** - Set breakpoints and step through code
4. **Check Variable Values** - Print or inspect actual vs expected values
5. **Look for Common Patterns** - Off-by-one errors, wrong operators, missing null checks

## File Modifications

Only modify the `EmployeeService.java` file. Do NOT modify:
- Test cases (`EmployeeServiceTest.java`)
- Entity classes
- Repository interfaces
- Configuration files

## Expected Results

After fixing all bugs, running the tests should produce:
```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
```

## Learning Objectives

By completing this exercise, you will practice:
- Reading and understanding test failures
- Identifying logic errors in code
- Understanding common bug patterns
- Working with JUnit test assertions
- Debugging Spring Boot applications
- Working with JPA and repositories
- Test-driven development concepts

## Good Luck! 🎯

Remember: The tests are your friend. They tell you exactly what's broken. Follow the clues they provide!

