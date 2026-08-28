package com.debugging.service;

import com.debugging.entity.Employee;
import com.debugging.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    // BUG 1: Bonus calculation multiplies by 0.01 instead of 0.1 (10%)
    public Double calculateBonus(Long employeeId) {
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        if (employee.isPresent()) {
            return employee.get().getSalary() * 0.01; // BUG: Should be 0.1
        }
        return 0.0;
    }
    
    // BUG 2: Wrong comparison operator - uses > instead of >=
    public List<Employee> getEmployeesByExperience(Integer minYears) {
        List<Employee> allEmployees = employeeRepository.findAll();
        return allEmployees.stream()
                .filter(e -> e.getYearsOfExperience() > minYears) // BUG: Should be >=
                .collect(Collectors.toList());
    }
    
    // BUG 3: Off-by-one error in raise calculation
    public Double applyRaise(Long employeeId, Double raisePercentage) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);
        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();
            Double currentSalary = employee.getSalary();
            Double newSalary = currentSalary + (currentSalary * raisePercentage / 100);
            employee.setSalary(newSalary - 1); // BUG: Subtracts 1 incorrectly
            employeeRepository.save(employee);
            return newSalary;
        }
        return 0.0;
    }
    
    // BUG 4: Incorrect net salary calculation (missing adjustment)
    public Double calculateNetSalary(Long employeeId, Double taxPercentage) {
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        if (employee.isPresent()) {
            Double salary = employee.get().getSalary();
            Double tax = salary * (taxPercentage / 100);
            return salary - tax + 100; // BUG: Should only subtract tax, not add 100
        }
        return 0.0;
    }
    
    // BUG 5: Null pointer risk - doesn't check if setYearsOfExperience is called
    public void promoteEmployee(Long employeeId, Integer additionalYears) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        employee.setYearsOfExperience(employee.getYearsOfExperience() + additionalYears); // BUG: No null check
        employeeRepository.save(employee);
    }
    
    // No bugs - working correctly for reference
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }
    
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }
    
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
    
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }
}

