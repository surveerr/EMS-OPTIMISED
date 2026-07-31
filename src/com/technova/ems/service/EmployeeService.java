package com.technova.ems.service;

import com.technova.ems.exception.DuplicateEmployeeException;
import com.technova.ems.exception.EmployeeNotFoundException;
import com.technova.ems.exception.StorageFullException;
import com.technova.ems.model.Employee;
import com.technova.ems.util.MasterData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Implements FR-005 to FR-010: registration, search, view, update, removal
 * and category-based daily work.
 */
public class EmployeeService {

    // JVM-scale safety (not a business rule)
    private static final int SAFETY_CAPACITY = 1_000_000;

    private final Map<String, Employee> employees;
    private int idSequence;

    public EmployeeService() {
        this.employees = new LinkedHashMap<>();
        this.idSequence = 0;
    }

    /** Generates a unique, system-generated Employee ID, e.g. EMP001 (FR-005). */
    private String generateEmployeeId() {
        idSequence++;
        return String.format("EMP%03d", idSequence);
    }

    public boolean isFull() {
        return employees.size() >= SAFETY_CAPACITY;
    }

    public int getCount() {
        return employees.size();
    }

    /**
     * Registers a new employee. The caller is responsible for collecting and
     * validating raw input; this method performs the storage-level checks.
     */
    public Employee registerEmployee(String name, int age, String gender, String email,
                                      String mobile, String departmentId, String employeeTypeId,
                                      double salary, String joiningDate, String status)
            throws StorageFullException, DuplicateEmployeeException {

        if (isFull()) {
            throw new StorageFullException("Employee storage has reached its safety capacity (" + SAFETY_CAPACITY + "). Cannot register more employees.");
        }
        if (findByEmail(email) != null) {
            throw new DuplicateEmployeeException("An employee with email '" + email + "' already exists.");
        }
        if (findByMobile(mobile) != null) {
            throw new DuplicateEmployeeException("An employee with mobile number '" + mobile + "' already exists.");
        }

        String id = generateEmployeeId();
        Employee employee = new Employee(id, name, age, gender, email, mobile,
                departmentId, employeeTypeId, salary, joiningDate, status);
        employees.put(id.toUpperCase(), employee);
        return employee;
    }

    public Employee findById(String employeeId) {
        if (employeeId == null) return null;
        return employees.get(employeeId.trim().toUpperCase());
    }

    public Employee findByEmail(String email) {
        if (email == null) return null;
        for (Employee e : employees.values()) {
            if (e.getEmail().equalsIgnoreCase(email.trim())) {
                return e;
            }
        }
        return null;
    }

    public Employee findByMobile(String mobile) {
        if (mobile == null) return null;
        for (Employee e : employees.values()) {
            if (e.getMobile().equals(mobile.trim())) {
                return e;
            }
        }
        return null;
    }

    /**
     * Returns all employees whose name contains the given text (case-insensitive).
     */
    public List<Employee> findByName(String name) {
        List<Employee> matches = new LinkedList<>();
        String needle = name.trim().toLowerCase();
        for (Employee e : employees.values()) {
            if (e.getName().toLowerCase().contains(needle)) {
                matches.add(e);
            }
        }
        return new ArrayList<>(matches);
    }

    public Employee getById(String employeeId) throws EmployeeNotFoundException {
        Employee e = findById(employeeId);
        if (e == null) {
            throw new EmployeeNotFoundException("No employee found with ID '" + employeeId + "'.");
        }
        return e;
    }

    /** Updates only the editable fields (FR-008); ID and Joining Date are immutable. */
    public void updateEmployee(String employeeId, String email, String mobile,
                                String departmentId, double salary, String status)
            throws EmployeeNotFoundException {
        Employee e = getById(employeeId);
        e.setEmail(email);
        e.setMobile(mobile);
        e.setDepartmentId(departmentId);
        e.setSalary(salary);
        e.setStatus(status);
    }

    /** Removes the given employee (FR-009). O(1) map removal - no array shifting needed. */
    public void removeEmployee(String employeeId) throws EmployeeNotFoundException {
        if (employeeId == null || employees.remove(employeeId.trim().toUpperCase()) == null) {
            throw new EmployeeNotFoundException("No employee found with ID '" + employeeId + "'.");
        }
    }

    /** Returns representative daily responsibilities for an employee's category (FR-010). */
    public String getDailyWork(Employee employee) {
        String type = MasterData.getEmployeeTypeName(employee.getEmployeeTypeId());
        switch (type) {
            case "Developer":
                return "Develop features, fix defects, review code.";
            case "Tester":
                return "Prepare test cases, execute tests, report defects.";
            case "HR Executive":
                return "Conduct interviews, manage records, coordinate onboarding.";
            case "Manager":
                return "Allocate tasks, monitor progress, review team performance.";
            default:
                return "No responsibilities defined for this employee category.";
        }
    }

    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }
}
