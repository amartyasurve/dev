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
    public Double calculateBonus(Long employeeId) {
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        if (employee.isPresent()) {
            return employee.get().getSalary() * 0.1;
        }
        return 0.0;
    }

    public List<Employee> getEmployeesByExperience(Integer minYears) {
        List<Employee> allEmployees = employeeRepository.findAll();
        return allEmployees.stream()
                .filter(e -> e.getYearsOfExperience() >= minYears)
                .collect(Collectors.toList());
    }

    public Double applyRaise(Long employeeId, Double raisePercentage) {
        Optional<Employee> optionalEmployee = employeeRepository.findById(employeeId);
        if (optionalEmployee.isPresent()) {
            Employee employee = optionalEmployee.get();
            Double currentSalary = employee.getSalary();
            Double newSalary = currentSalary + (currentSalary * raisePercentage / 100);
            employee.setSalary(newSalary);
            employeeRepository.save(employee);
            return newSalary;
        }
        return 0.0;
    }

    public Double calculateNetSalary(Long employeeId, Double taxPercentage) {
        Optional<Employee> employee = employeeRepository.findById(employeeId);
        if (employee.isPresent()) {
            Double salary = employee.get().getSalary();
            Double tax = salary * (taxPercentage / 100);
            return salary - tax;
        }
        return 0.0;
    }

    public void promoteEmployee(Long employeeId, Integer additionalYears) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        employee.setYearsOfExperience(employee.getYearsOfExperience() + additionalYears);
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

