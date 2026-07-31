package com.technova.ems.service;

import com.technova.ems.model.Employee;
import com.technova.ems.util.MasterData;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates business reports from the latest in-memory employee data (Section 7).
 */
public class ReportService {

    private final EmployeeService employeeService;

    public ReportService(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    public void printStatusCounts() {
        List<Employee> all = employeeService.getAllEmployees();
        if (all.isEmpty()) {
            System.out.println(" [INFO] No employee data is available to report.");
            return;
        }

        Map<String, Integer> statusCounts = new LinkedHashMap<>();
        for (String status : MasterData.STATUSES) {
            statusCounts.put(status, 0);
        }
        for (Employee e : all) {
            statusCounts.put(e.getStatus(), statusCounts.getOrDefault(e.getStatus(), 0) + 1);
        }

        System.out.println("\n --- Employee Status Report ---");
        System.out.println(" Total Employees    : " + all.size());
        System.out.println(" Active Employees   : " + statusCounts.getOrDefault("Active", 0));
        System.out.println(" Inactive Employees : " + statusCounts.getOrDefault("Inactive", 0));
        System.out.println(" Suspended Employees: " + statusCounts.getOrDefault("Suspended", 0));
    }

    public void printDepartmentWiseCounts() {
        List<Employee> all = employeeService.getAllEmployees();
        if (all.isEmpty()) {
            System.out.println(" [INFO] No employee data is available to report.");
            return;
        }

        Map<String, Integer> deptCounts = new LinkedHashMap<>();
        for (Employee e : all) {
            String deptName = MasterData.getDepartmentName(e.getDepartmentId());
            deptCounts.put(deptName, deptCounts.getOrDefault(deptName, 0) + 1);
        }

        System.out.println("\n --- Department-wise Employee Count ---");
        for (String deptName : MasterData.getDepartmentMasterView().values()) {
            System.out.printf(" %-22s : %d%n", deptName, deptCounts.getOrDefault(deptName, 0));
        }
    }

    public void printEmployeeTypeWiseCounts() {
        List<Employee> all = employeeService.getAllEmployees();
        if (all.isEmpty()) {
            System.out.println(" [INFO] No employee data is available to report.");
            return;
        }

        Map<String, Integer> typeCounts = new LinkedHashMap<>();
        for (Employee e : all) {
            String typeName = MasterData.getEmployeeTypeName(e.getEmployeeTypeId());
            typeCounts.put(typeName, typeCounts.getOrDefault(typeName, 0) + 1);
        }

        System.out.println("\n --- Employee Type-wise Count ---");
        for (String typeName : MasterData.getEmployeeTypeMasterView().values()) {
            System.out.printf(" %-15s : %d%n", typeName, typeCounts.getOrDefault(typeName, 0));
        }
    }

    public void printSalaryReport() {
        List<Employee> all = employeeService.getAllEmployees();
        if (all.isEmpty()) {
            System.out.println(" [INFO] No employee data is available to report.");
            return;
        }
        double highest = all.get(0).getSalary();
        double lowest = all.get(0).getSalary();
        double total = 0;
        for (Employee e : all) {
            if (e.getSalary() > highest) highest = e.getSalary();
            if (e.getSalary() < lowest) lowest = e.getSalary();
            total += e.getSalary();
        }
        double average = total / all.size();
        System.out.println("\n --- Salary Report ---");
        System.out.printf(" Highest Salary : %.2f%n", highest);
        System.out.printf(" Lowest Salary  : %.2f%n", lowest);
        System.out.printf(" Average Salary : %.2f%n", average);
    }
}
