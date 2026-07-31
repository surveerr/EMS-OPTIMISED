package com.technova.ems.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Predefined business master data (Section 8 of the BRS).
 */
public class MasterData {

    // ----- Department Master (8.1): Department ID -> Department Name -----
    private static final Map<String, String> DEPARTMENTS = new LinkedHashMap<>();
    static {
        DEPARTMENTS.put("D001", "Software Development");
        DEPARTMENTS.put("D002", "Quality Assurance (QA)");
        DEPARTMENTS.put("D003", "Human Resources (HR)");
        DEPARTMENTS.put("D004", "Project Management");
    }

    // ----- Employee Type Master (8.2): Employee Type ID -> Employee Type Name -----
    private static final Map<String, String> EMPLOYEE_TYPES = new LinkedHashMap<>();
    static {
        EMPLOYEE_TYPES.put("ET001", "Developer");
        EMPLOYEE_TYPES.put("ET002", "Tester");
        EMPLOYEE_TYPES.put("ET003", "HR Executive");
        EMPLOYEE_TYPES.put("ET004", "Manager");
    }

    // ----- Other Master Values (8.3) -----
    public static final List<String> GENDERS =
            Collections.unmodifiableList(Arrays.asList("Male", "Female", "Other"));
    public static final List<String> STATUSES =
            Collections.unmodifiableList(Arrays.asList("Active", "Inactive", "Suspended"));
    public static final List<String> SEARCH_CRITERIA =
            Collections.unmodifiableList(Arrays.asList("Employee ID", "Employee Name", "Email Address", "Mobile Number"));

    private static String key(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    public static String getDepartmentName(String id) {
        return DEPARTMENTS.getOrDefault(key(id), "Unknown");
    }

    public static String getEmployeeTypeName(String id) {
        return EMPLOYEE_TYPES.getOrDefault(key(id), "Unknown");
    }

    public static boolean isValidDepartment(String id) {
        return DEPARTMENTS.containsKey(key(id));
    }

    public static boolean isValidEmployeeType(String id) {
        return EMPLOYEE_TYPES.containsKey(key(id));
    }

    public static boolean isValidGender(String value) {
        return containsIgnoreCase(GENDERS, value);
    }

    public static boolean isValidStatus(String value) {
        return containsIgnoreCase(STATUSES, value);
    }

    private static boolean containsIgnoreCase(List<String> list, String value) {
        if (value == null) return false;
        for (String item : list) {
            if (item.equalsIgnoreCase(value.trim())) return true;
        }
        return false;
    }

    /**
     * Read-only view of the Department master (insertion order preserved),
     * used by ReportService to drive department-wise counting.
     */
    public static Map<String, String> getDepartmentMasterView() {
        return Collections.unmodifiableMap(DEPARTMENTS);
    }

    /**
     * Read-only view of the Employee Type master (insertion order preserved),
     * used by ReportService to drive type-wise counting.
     */
    public static Map<String, String> getEmployeeTypeMasterView() {
        return Collections.unmodifiableMap(EMPLOYEE_TYPES);
    }

    /** Prints the Department Master as a reference table for the user. */
    public static void printDepartments() {
        System.out.println("  Department Master:");
        for (Map.Entry<String, String> entry : DEPARTMENTS.entrySet()) {
            System.out.printf("   %s - %s%n", entry.getKey(), entry.getValue());
        }
    }

    /** Prints the Employee Type Master as a reference table for the user. */
    public static void printEmployeeTypes() {
        System.out.println("  Employee Type Master:");
        for (Map.Entry<String, String> entry : EMPLOYEE_TYPES.entrySet()) {
            System.out.printf("   %s - %s%n", entry.getKey(), entry.getValue());
        }
    }

    public static void printGenders() {
        System.out.println("  Gender options: " + String.join(", ", GENDERS));
    }

    public static void printStatuses() {
        System.out.println("  Status options: " + String.join(", ", STATUSES));
    }
}
