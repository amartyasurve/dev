# Spring Boot Debugging Interview Challenges - Complete Setup

## Overview

This directory contains **two comprehensive debugging exercises** designed for different interview levels:

1. **Junior / SE1 Level** - `/dev` (Employee Management System)
2. **Senior / SE2 Level** - `/dev-se2` (Order Management System)

Both projects are production-ready Spring Boot applications with intentional bugs for testing debugging skills.

---

## Assignment 1: SE1/Junior Level Challenge ✅

**Location:** `/Users/amartyasurve/Desktop/learn/DEV/dev`

### Difficulty: Beginner to Intermediate
- **Duration:** 20-30 minutes
- **Bugs:** 5 intentional bugs
- **Tests:** 10 comprehensive tests
- **Focus:** Logic errors, arithmetic mistakes, null checks

### The Bugs (SE1)
1. **Bonus Calculation** - Wrong decimal (0.01 vs 0.1)
2. **Comparison Operator** - Uses > instead of >=
3. **Off-by-One Error** - Subtracts 1 incorrectly from salary
4. **Magic Number** - Adds 100 to net salary calculation
5. **Null Pointer Risk** - Missing null check on employee

### Quick Start
```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev
mvn clean test
```

### Documentation
- **README.md** - Business domain, bugs overview, how to run
- **INTERVIEWER_GUIDE.md** - Detailed solutions and evaluation criteria

### Success Indicators
- All 10 tests pass
- Proper error handling
- Understanding of basic Java/Spring patterns

---

## Assignment 2: SE2/Senior Level Challenge ✅

**Location:** `/Users/amartyasurve/Desktop/learn/DEV/dev-se2`

### Difficulty: Advanced
- **Duration:** 45-90 minutes (ideal: 60 min)
- **Bugs:** 10 intentional bugs
- **Tests:** 15 comprehensive integration tests
- **Focus:** Concurrency, state management, complex business logic

### The Bugs (SE2)

**InventoryService (Bugs 1-3):**
1. Race condition - No locking in reservation
2. Wrong field modification - Releases wrong quantity
3. Wrong condition - Confirms on available not reserved

**DiscountService (Bugs 4-6):**
4. Discount replacement - Premium overwrites bulk
5. Wrong operator - OR instead of AND
6. Incorrect threshold - > instead of >= for shipping

**OrderService (Bugs 7-10):**
7. Missing validation - No MOQ check
8. Ignored error - Reservation failure not handled
9. Wrong method - Calls confirm instead of release on cancel
10. Missing status update - Order remains PENDING

### Quick Start
```bash
cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2
mvn clean test
```

### Documentation
- **README.md** - Comprehensive domain explanation and architecture
- **INTERVIEWER_GUIDE.md** - Detailed bug analysis with solutions
- **QUICK_START.md** - Quick reference for candidates

### Success Indicators
- At least 8/10 bugs fixed
- Demonstrates understanding of transactions
- Proper error handling
- State consistency validation
- Concurrency awareness

---

## Comparison Matrix

| Aspect | SE1 | SE2 |
|--------|-----|-----|
| **Duration** | 20-30 min | 45-90 min |
| **Bugs** | 5 | 10 |
| **Tests** | 10 | 15 |
| **Services** | 1 | 3 |
| **Concurrency** | No | Yes (Race Condition) |
| **State Mgmt** | Simple | Complex |
| **Integration** | No | Yes (Full Stack) |
| **Error Handling** | Basic | Advanced |
| **Technology Focus** | Basic Java | Spring Boot Architecture |

---

## How to Use in Interviews

### For SE1/Junior Candidates
1. Send them to `/dev` directory
2. Ask them to run: `mvn clean test`
3. Have them fix bugs in `EmployeeService.java`
4. All tests should pass
5. Discuss their approach and understanding

**Time:** 20-30 minutes for excellent candidates

### For SE2/Senior Candidates
1. Send them to `/dev-se2` directory
2. Ask them to run: `mvn clean test`
3. Have them fix bugs in service files
4. All tests should pass
5. Discuss architecture, patterns, and trade-offs

**Time:** 45-90 minutes depending on candidate level

---

## Setting Up for Interview

### Before Interview
```bash
# Verify both projects build
cd /Users/amartyasurve/Desktop/learn/DEV/dev
mvn clean test

cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2
mvn clean test
```

### During Interview
1. Share screen or provide directory access
2. Have candidate run tests to see failures
3. Give them time to explore the code
4. Observe their debugging approach
5. Don't provide hints unless stuck (SE2 can ask clarifying questions)

### After Interview
1. Have them explain their fixes
2. Discuss improvements
3. Ask architectural questions
4. Evaluate approach and understanding

---

## Documentation Structure

Each project includes:

### README.md
- Business domain explanation
- Project structure
- Bug descriptions
- How to run tests
- Debugging strategy
- Learning objectives

### INTERVIEWER_GUIDE.md
- Testing how to run
- Expected results
- Detailed bug analysis
- Solutions with explanations
- Evaluation rubrics
- Discussion points
- Time expectations

### QUICK_START.md (SE2 only)
- Quick reference guide
- Differences from SE1
- Summary of bugs
- Testing tips
- Success criteria

---

## Interview Evaluation

### SE1 Level Expectations

**Excellent (5/5 bugs fixed):**
- All tests pass
- Minimal, clean fixes
- Shows understanding of logic

**Strong (4/5 bugs fixed):**
- Most tests pass
- Good debugging approach
- Minor issues remain

**Competent (3/5 bugs fixed):**
- Half tests pass
- Shows basic understanding
- Needs guidance on some bugs

**Developing (<3/5 bugs fixed):**
- Struggles with debugging
- Limited understanding
- Needs significant help

### SE2 Level Expectations

**Outstanding (9-10/10 bugs fixed):**
- All tests pass
- Understands concurrency
- Proper error handling
- Code quality improvements

**Strong (7-8/10 bugs fixed):**
- Most critical bugs fixed
- Good debugging methodology
- Handles main scenarios

**Competent (5-6/10 bugs fixed):**
- Simpler bugs fixed well
- Struggles with complex logic
- May miss concurrency issues

**Developing (<5/10 bugs fixed):**
- Few bugs identified
- Poor debugging approach
- Fundamental gaps

---

## Key Interview Questions

### For SE1 Candidates
1. "Walk me through how you debugged that bonus calculation bug."
2. "Why was the null check important?"
3. "How would you prevent off-by-one errors?"
4. "Explain the comparison operator bug and its impact."

### For SE2 Candidates
1. "Explain the race condition and why it's dangerous."
2. "Why does order cancellation fail and how did you fix it?"
3. "What Spring annotations help prevent these issues?"
4. "Design a solution to prevent state inconsistencies."
5. "How would you test concurrency issues?"

---

## Technology Stack

### Both Projects
- **Java 17**
- **Spring Boot 3.1.5**
- **Spring Data JPA**
- **Hibernate ORM**
- **H2 In-Memory Database**
- **JUnit 5**
- **Maven 3.6+**

### SE2 Additional
- **Mockito** (for testing)
- **Spring Transaction Management**

---

## Project Statistics

### SE1 Challenge
- Lines of Code (Service): ~120
- Test Cases: 10
- Assertions: 25+
- Coverage Areas: Math, Logic, Validation
- Complexity: Low to Medium

### SE2 Challenge
- Lines of Code (Services): ~350
- Test Cases: 15
- Assertions: 35+
- Coverage Areas: Business Logic, Transactions, Concurrency
- Complexity: Medium to High

---

## Common Follow-Ups After Debugging

### SE1 Level
After all bugs are fixed:
1. "Add a new salary calculation method"
2. "Write additional test cases"
3. "Refactor for better code quality"
4. "Add input validation"

### SE2 Level
After all bugs are fixed:
1. "Implement REST API endpoints"
2. "Add Bean Validation annotations"
3. "Create custom exception classes"
4. "Implement caching strategy"
5. "Add concurrency stress tests"
6. "Design for 10x scale"

---

## Tips for Interviewers

### Observation Points
- How do they read test failure messages?
- Do they understand the business domain?
- Can they trace code across services?
- Do they consider edge cases?
- Are they systematic or random?
- Do they verify fixes thoroughly?
- How do they communicate?

### Red Flags
- ❌ Not running tests first
- ❌ Making random changes
- ❌ Not reading error messages
- ❌ No verification after fixes
- ❌ Can't explain their fixes

### Green Flags
- ✅ Methodical debugging approach
- ✅ Careful reading of test descriptions
- ✅ Verification with multiple test runs
- ✅ Clear explanation of root causes
- ✅ Awareness of edge cases

---

## Troubleshooting

### Tests fail on compile
```bash
mvn clean install
```

### LazyInitialization errors
- Service methods should be `@Transactional`
- Tests should be `@SpringBootTest`

### Build takes too long
- First run: Downloads dependencies (expected)
- Subsequent runs: Should be quick

### Specific test fails
```bash
mvn test -Dtest=TestClassName#testMethodName
```

---

## License & Usage

These interview challenges are designed for internal use only. Feel free to:
- ✅ Use for technical interviews
- ✅ Modify for your specific needs
- ✅ Create variations
- ✅ Share learnings

Do NOT:
- ❌ Share publicly or with competitors
- ❌ Use without modification
- ❌ Remove attribution

---

## Summary

You now have two excellent debugging interview challenges:

1. **SE1 Challenge** (`/dev`) - Perfect for junior engineers, quick assessment
2. **SE2 Challenge** (`/dev-se2`) - Perfect for senior engineers, comprehensive evaluation

Both are production-quality Spring Boot applications with carefully crafted bugs that reveal debugging skills, code comprehension, and engineering practices.

**Happy interviewing!** 🎯

---

**Last Updated:** August 28, 2026
**Version:** 2.0

### Quick Command Reference

```bash
# SE1 Challenge
cd /Users/amartyasurve/Desktop/learn/DEV/dev && mvn clean test

# SE2 Challenge  
cd /Users/amartyasurve/Desktop/learn/DEV/dev-se2 && mvn clean test

# View specific test
mvn test -Dtest=OrderServiceIntegrationTest#testDiscountCalculationForPremiumCustomer
```

