package com.technova.ems;

import com.technova.ems.exception.DuplicateEmployeeException;
import com.technova.ems.exception.EmployeeNotFoundException;
import com.technova.ems.exception.StorageFullException;
import com.technova.ems.model.Employee;
import com.technova.ems.service.AuthenticationService;
import com.technova.ems.service.EmployeeService;
import com.technova.ems.service.ReportService;
import com.technova.ems.util.MasterData;
import com.technova.ems.util.ValidationUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class EMSApplication {

    private static final String APP_NAME = "Employee Management System (EMS)";
    private static final String COMPANY_NAME = "TechNova Solutions Pvt. Ltd.";
    private static final String VERSION = "1.0";

    private final Scanner scanner;
    private final AuthenticationService authService;
    private final EmployeeService employeeService;
    private final ReportService reportService;

    public EMSApplication() {
        this.scanner = new Scanner(System.in);
        this.authService = new AuthenticationService();
        this.employeeService = new EmployeeService();
        this.reportService = new ReportService(employeeService);
    }

    public static void main(String[] args) {
        EMSApplication app = new EMSApplication();
        app.run();
    }

    // FR-001 : Application Startup / Welcome Screen
    private void run() {
        showWelcomeScreen();

        boolean loggedIn = authService.login(scanner);
        if (!loggedIn) {
            closeApplication();
            return;
        }

        boolean running = true;
        while (running) {
            int choice = showDashboardAndGetChoice();
            switch (choice) {
                case 1:
                    employeeManagementMenu();
                    break;
                case 2:
                    reportsMenu();
                    break;
                case 3:
                    authService.logout();
                    boolean reLoggedIn = authService.login(scanner);
                    if (!reLoggedIn) {
                        running = false;
                    }
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println(" [ERROR] Invalid selection. Please choose a valid menu option.");
            }
        }
        closeApplication();
    }

    private void showWelcomeScreen() {
        System.out.println("========================================================");
        System.out.println("            " + COMPANY_NAME);
        System.out.println("            " + APP_NAME);
        System.out.println("            Version: " + VERSION);
        System.out.println("========================================================");
        System.out.println("   Welcome! Redirecting you to the Login screen...");
        System.out.println("========================================================");
    }

    private void closeApplication() {
        System.out.println("\n========================================================");
        System.out.println(" Thank you for using the " + APP_NAME + ". Goodbye!");
        System.out.println("========================================================");
        scanner.close();
    }

    // Dashboard (FM-002)
    private int showDashboardAndGetChoice() {
        System.out.println("\n===================== DASHBOARD =====================");
        System.out.println(" Logged in as: " + authService.getLoggedInUser());
        System.out.println(" 1. Employee Management");
        System.out.println(" 2. Reports");
        System.out.println(" 3. Logout");
        System.out.println(" 4. Exit Application");
        System.out.println("======================================================");
        return readInt(" Enter your choice: ");
    }

    // Employee Management Menu (FM-003..FM-008)
    private void employeeManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------- EMPLOYEE MANAGEMENT -----------------");
            System.out.println(" 1. Register Employee");
            System.out.println(" 2. Search Employee");
            System.out.println(" 3. View Employee Details");
            System.out.println(" 4. Update Employee");
            System.out.println(" 5. Remove Employee");
            System.out.println(" 6. Employee Daily Work");
            System.out.println(" 7. Back to Dashboard");
            System.out.println("--------------------------------------------------------");
            int choice = readInt(" Enter your choice: ");

            switch (choice) {
                case 1: registerEmployeeFlow(); break;
                case 2: searchEmployeeFlow(); break;
                case 3: viewEmployeeFlow(); break;
                case 4: updateEmployeeFlow(); break;
                case 5: removeEmployeeFlow(); break;
                case 6: dailyWorkFlow(); break;
                case 7: back = true; break;
                default: System.out.println(" [ERROR] Invalid selection. Please choose a valid menu option.");
            }
        }
    }

    // FR-005 : Employee Registration
    private void registerEmployeeFlow() {
        System.out.println("\n----- Register New Employee -----");

        String name = readName("Employee Name");
        int age = readAge("Age");

        MasterData.printGenders();
        String gender = readGender("Gender");

        String email = readEmail("Email Address");
        String mobile = readMobile("Mobile Number");

        MasterData.printDepartments();
        String departmentId = readDepartmentId("Department ID");

        MasterData.printEmployeeTypes();
        String employeeTypeId = readEmployeeTypeId("Employee Type ID");

        double salary = readSalary("Salary");

        String joiningDate = readDate("Joining Date (dd-MM-yyyy)");

        MasterData.printStatuses();
        String status = readStatus("Employment Status");

        try {
            Employee employee = employeeService.registerEmployee(name, age, gender, email, mobile,
                    departmentId, employeeTypeId, salary, joiningDate, status);
            System.out.println("\n [SUCCESS] Employee registered successfully!");
            System.out.println(" Assigned Employee ID: " + employee.getEmployeeId());
        } catch (StorageFullException e) {
            System.out.println("\n [ERROR] " + e.getMessage());
        } catch (DuplicateEmployeeException e) {
            System.out.println("\n [ERROR] " + e.getMessage());
        }
    }

    // FR-006 : Search Employee
    private void searchEmployeeFlow() {
        System.out.println("\n----- Search Employee -----");
        System.out.println(" 1. Employee ID");
        System.out.println(" 2. Employee Name");
        System.out.println(" 3. Email Address");
        System.out.println(" 4. Mobile Number");
        int choice = readInt(" Select search criteria: ");

        switch (choice) {
            case 1: {
                String id = readNonBlank("Enter Employee ID");
                Employee e = employeeService.findById(id);
                printSearchResult(e == null ? new ArrayList<Employee>() : Arrays.asList(e));
                break;
            }
            case 2: {
                String name = readNonBlank("Enter Employee Name (or part of it)");
                printSearchResult(employeeService.findByName(name));
                break;
            }
            case 3: {
                String email = readNonBlank("Enter Email Address");
                Employee e = employeeService.findByEmail(email);
                printSearchResult(e == null ? new ArrayList<Employee>() : Arrays.asList(e));
                break;
            }
            case 4: {
                String mobile = readNonBlank("Enter Mobile Number");
                Employee e = employeeService.findByMobile(mobile);
                printSearchResult(e == null ? new ArrayList<Employee>() : Arrays.asList(e));
                break;
            }
            default:
                System.out.println(" [ERROR] Invalid search criteria selected.");
        }
    }

    private void printSearchResult(List<Employee> results) {
        if (results.isEmpty()) {
            System.out.println("\n [INFO] No matching employee found.");
            return;
        }
        System.out.println("\n ID       | Name                 | Department             | Type         | Status");
        System.out.println(" ---------------------------------------------------------------------------------");
        for (Employee e : results) {
            System.out.println(" " + e);
        }
    }

    // FR-007 : View Employee Details
    private void viewEmployeeFlow() {
        System.out.println("\n----- View Employee Details -----");
        String id = readNonBlank("Enter Employee ID");
        try {
            Employee e = employeeService.getById(id);
            System.out.println();
            System.out.println(e.toDetailedString());
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
        }
    }

    // FR-008 : Update Employee
    private void updateEmployeeFlow() {
        System.out.println("\n----- Update Employee -----");
        String id = readNonBlank("Enter Employee ID to update");

        Employee existing;
        try {
            existing = employeeService.getById(id);
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
            return;
        }

        System.out.println(" Current details:");
        System.out.println(existing.toDetailedString());
        System.out.println(" Enter new values for editable fields (Employee ID and Joining Date cannot be changed).");

        String email = readEmail("New Email Address");
        String mobile = readMobile("New Mobile Number");

        MasterData.printDepartments();
        String departmentId = readDepartmentId("New Department ID");

        double salary = readSalary("New Salary");

        MasterData.printStatuses();
        String status = readStatus("New Employment Status");

        try {
            employeeService.updateEmployee(id, email, mobile, departmentId, salary, status);
            System.out.println("\n [SUCCESS] Employee '" + id + "' updated successfully.");
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
        }
    }

    // FR-009 : Remove Employee
    private void removeEmployeeFlow() {
        System.out.println("\n----- Remove Employee -----");
        String id = readNonBlank("Enter Employee ID to remove");

        Employee existing;
        try {
            existing = employeeService.getById(id);
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
            return;
        }

        System.out.println(" You are about to remove the following employee:");
        System.out.println(existing.toDetailedString());
        String confirm = readNonBlank("Type YES to confirm removal");

        if (!confirm.equalsIgnoreCase("YES")) {
            System.out.println(" [INFO] Removal cancelled.");
            return;
        }

        try {
            employeeService.removeEmployee(id);
            System.out.println(" [SUCCESS] Employee '" + id + "' removed successfully.");
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
        }
    }

    // FR-010 : Employee Daily Work
    private void dailyWorkFlow() {
        System.out.println("\n----- Employee Daily Work -----");
        String id = readNonBlank("Enter Employee ID");
        try {
            Employee e = employeeService.getById(id);
            System.out.println("\n " + e.getName() + " (" + MasterData.getEmployeeTypeName(e.getEmployeeTypeId()) + ") - Today's responsibilities:");
            System.out.println(" -> " + employeeService.getDailyWork(e));
        } catch (EmployeeNotFoundException ex) {
            System.out.println(" [ERROR] " + ex.getMessage());
        }
    }

    // Reports Menu (FR-011)
    private void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------- REPORTS -----------------------");
            System.out.println(" 1. Employee Status Report (Total/Active/Inactive/Suspended)");
            System.out.println(" 2. Department-wise Count");
            System.out.println(" 3. Employee Type-wise Count");
            System.out.println(" 4. Salary Report (Highest/Lowest/Average)");
            System.out.println(" 5. Back to Dashboard");
            System.out.println("--------------------------------------------------------");
            int choice = readInt(" Enter your choice: ");

            switch (choice) {
                case 1: reportService.printStatusCounts(); break;
                case 2: reportService.printDepartmentWiseCounts(); break;
                case 3: reportService.printEmployeeTypeWiseCounts(); break;
                case 4: reportService.printSalaryReport(); break;
                case 5: back = true; break;
                default: System.out.println(" [ERROR] Invalid selection. Please choose a valid menu option.");
            }
        }
    }

    // Input helpers (Section 9 / 10 - validation & graceful error handling)
    // Each method loops until valid input is supplied; plain Core Java only.
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(" [ERROR] Please enter a valid whole number.");
            }
        }
    }

    private String readNonBlank(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (ValidationUtil.isNotBlank(value)) return value;
            System.out.println(" [ERROR] " + label + " cannot be blank. Please try again.");
        }
    }

    private String readName(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (ValidationUtil.isValidName(value)) return value;
            System.out.println(" [ERROR] Name must contain only letters/spaces and cannot be blank.");
        }
    }

    private int readAge(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (ValidationUtil.isValidAge(value)) return value;
                System.out.println(" [ERROR] Age must be a valid number between 18 and 60.");
            } catch (NumberFormatException e) {
                System.out.println(" [ERROR] Age must be a valid number between 18 and 60.");
            }
        }
    }

    private String readGender(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (MasterData.isValidGender(value)) return value;
            System.out.println(" [ERROR] Please enter a valid gender from the list above.");
        }
    }

    private String readEmail(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (ValidationUtil.isValidEmail(value)) return value;
            System.out.println(" [ERROR] Please enter a valid email address (e.g. name@example.com).");
        }
    }

    private String readMobile(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (ValidationUtil.isValidMobile(value)) return value;
            System.out.println(" [ERROR] Please enter a valid 10-digit mobile number starting with 6-9.");
        }
    }

    private String readDepartmentId(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (MasterData.isValidDepartment(value)) return value;
            System.out.println(" [ERROR] Please enter a valid Department ID from the list above.");
        }
    }

    private String readEmployeeTypeId(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (MasterData.isValidEmployeeType(value)) return value;
            System.out.println(" [ERROR] Please enter a valid Employee Type ID from the list above.");
        }
    }

    private double readSalary(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (ValidationUtil.isValidSalary(value)) return value;
                System.out.println(" [ERROR] Salary must be a valid positive number.");
            } catch (NumberFormatException e) {
                System.out.println(" [ERROR] Salary must be a valid positive number.");
            }
        }
    }

    private String readDate(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (ValidationUtil.isValidDate(value)) return value;
            System.out.println(" [ERROR] Please enter a valid date in dd-MM-yyyy format (not in the future).");
        }
    }

    private String readStatus(String label) {
        while (true) {
            System.out.print(" " + label + ": ");
            String value = scanner.nextLine().trim();
            if (MasterData.isValidStatus(value)) return value;
            System.out.println(" [ERROR] Please enter a valid status from the list above.");
        }
    }
}
