package com.debugging.service;

import com.debugging.entity.Employee;
import com.debugging.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class EmployeeServiceTest {
    
    @Autowired
    private EmployeeService employeeService;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    private Employee testEmployee;
    
    @BeforeEach
    public void setUp() {
        employeeRepository.deleteAll();
        testEmployee = new Employee("John Doe", "john@example.com", 100000.0, 5);
        testEmployee = employeeRepository.save(testEmployee);
    }
    
    @Test
    public void testCalculateBonusCorrectly() {
        // BUG FIX TEST 1: Bonus should be 10% of salary, not 1%
        Double bonus = employeeService.calculateBonus(testEmployee.getId());
        
        // Expected: 100000 * 0.1 = 10000
        Double expectedBonus = 10000.0;
        
        assertEquals(expectedBonus, bonus, 0.01, 
                "Bonus calculation is incorrect. Expected 10% bonus (10000.0), but got " + bonus);
    }
    
    @Test
    public void testGetEmployeesByExperienceInclusiveBoundary() {
        // BUG FIX TEST 2: Should include employees with exact years of experience
        Employee emp1 = new Employee("Alice", "alice@example.com", 80000.0, 5);
        Employee emp2 = new Employee("Bob", "bob@example.com", 75000.0, 4);
        Employee emp3 = new Employee("Charlie", "charlie@example.com", 70000.0, 6);
        
        employeeRepository.save(emp1);
        employeeRepository.save(emp2);
        employeeRepository.save(emp3);
        
        // Get employees with at least 5 years of experience
        List<Employee> employees = employeeService.getEmployeesByExperience(5);
        
        // Should include: testEmployee (5 years), emp1 (5 years), emp3 (6 years)
        // Total: 4 employees (including testEmployee from setUp with 5 years)
        assertTrue(employees.stream().anyMatch(e -> e.getYearsOfExperience() == 5),
                "Should include employees with exactly 5 years of experience");
        
        assertEquals(3, employees.size(), 
                "Should include 3 employees with at least 5 years of experience (>= 5 years)");
    }
    
    @Test
    public void testApplyRaiseCorrectly() {
        // BUG FIX TEST 3: Raise should be calculated correctly without subtracting 1
        Double initialSalary = testEmployee.getSalary();
        Double raisePercentage = 10.0; // 10% raise
        
        Double raisedSalary = employeeService.applyRaise(testEmployee.getId(), raisePercentage);
        
        // Expected: 100000 + (100000 * 10 / 100) = 110000
        Double expectedSalary = 110000.0;
        
        assertEquals(expectedSalary, raisedSalary, 0.01,
                "Raise calculation is incorrect. Expected " + expectedSalary + ", but got " + raisedSalary);
        
        // Verify in database as well
        Employee updatedEmployee = employeeRepository.findById(testEmployee.getId()).orElse(null);
        assertNotNull(updatedEmployee);
        assertEquals(expectedSalary, updatedEmployee.getSalary(), 0.01,
                "Salary in database is not updated correctly");
    }
    
    @Test
    public void testCalculateNetSalaryCorrectly() {
        // BUG FIX TEST 4: Net salary should only deduct tax, not add arbitrary amount
        Double netSalary = employeeService.calculateNetSalary(testEmployee.getId(), 20.0); // 20% tax
        
        // Expected: 100000 - (100000 * 20 / 100) = 80000
        Double expectedNetSalary = 80000.0;
        
        assertEquals(expectedNetSalary, netSalary, 0.01,
                "Net salary calculation is incorrect. Expected " + expectedNetSalary + ", but got " + netSalary);
    }
    
    @Test
    public void testPromoteEmployeeWithoutNullPointer() {
        // BUG FIX TEST 5: Should not throw NullPointerException
        int additionalYears = 3;
        int initialExperience = testEmployee.getYearsOfExperience();
        
        // This should not throw an exception
        assertDoesNotThrow(() -> {
            employeeService.promoteEmployee(testEmployee.getId(), additionalYears);
        }, "promoteEmployee should handle null check properly");
        
        // Verify the years of experience were updated
        Employee promotedEmployee = employeeRepository.findById(testEmployee.getId()).orElse(null);
        assertNotNull(promotedEmployee);
        assertEquals(initialExperience + additionalYears, promotedEmployee.getYearsOfExperience(),
                "Years of experience not updated correctly after promotion");
    }
    
    @Test
    public void testSaveEmployeeWorks() {
        // Test that works correctly (no bugs)
        Employee newEmployee = new Employee("Jane Smith", "jane@example.com", 95000.0, 3);
        Employee savedEmployee = employeeService.saveEmployee(newEmployee);
        
        assertNotNull(savedEmployee.getId(), "Employee ID should be generated");
        assertTrue(savedEmployee.getId() > 0, "Employee ID should be positive");
    }
    
    @Test
    public void testGetEmployeeById() {
        // Test that works correctly (no bugs)
        Optional<Employee> employee = employeeService.getEmployeeById(testEmployee.getId());
        assertTrue(employee.isPresent(), "Employee should be found");
        assertEquals("John Doe", employee.get().getName());
    }
    
    @Test
    public void testGetAllEmployees() {
        // Test that works correctly (no bugs)
        List<Employee> employees = employeeService.getAllEmployees();
        assertFalse(employees.isEmpty(), "Should return employees");
        assertTrue(employees.size() >= 1, "Should have at least one employee");
    }
    
    @Test
    public void testBonusCalculationEdgeCase() {
        // Additional test: Test bonus calculation with different salary
        Employee emp = new Employee("Carol", "carol@example.com", 50000.0, 2);
        emp = employeeRepository.save(emp);
        
        Double bonus = employeeService.calculateBonus(emp.getId());
        Double expectedBonus = 5000.0; // 10% of 50000
        
        assertEquals(expectedBonus, bonus, 0.01,
                "Bonus for 50000 salary should be 5000 (10%), not 500 (1%)");
    }
    
    @Test
    public void testMultipleRaises() {
        // Test applying multiple raises sequentially
        Double currentSalary = employeeService.getEmployeeById(testEmployee.getId()).get().getSalary();
        
        // First raise of 5%
        employeeService.applyRaise(testEmployee.getId(), 5.0);
        Double salaryAfterFirstRaise = employeeService.getEmployeeById(testEmployee.getId()).get().getSalary();
        Double expectedAfterFirstRaise = currentSalary * 1.05;
        
        assertEquals(expectedAfterFirstRaise, salaryAfterFirstRaise, 0.01,
                "First raise calculation is incorrect");
        
        // Second raise of 5%
        employeeService.applyRaise(testEmployee.getId(), 5.0);
        Double salaryAfterSecondRaise = employeeService.getEmployeeById(testEmployee.getId()).get().getSalary();
        Double expectedAfterSecondRaise = expectedAfterFirstRaise * 1.05;
        
        assertEquals(expectedAfterSecondRaise, salaryAfterSecondRaise, 0.01,
                "Second raise calculation is incorrect");
    }
}

