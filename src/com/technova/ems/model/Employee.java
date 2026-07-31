package com.technova.ems.model;

import com.technova.ems.util.MasterData;

/**
 * Represents an Employee business entity.
 * Employee ID and Joining Date are non-editable once set (per FR-008).
 */
public class Employee {

    private final String employeeId;      // system-generated, unique, non-editable
    private String name;
    private int age;
    private String gender;                 // Male / Female / Other
    private String email;
    private String mobile;
    private String departmentId;           // D001..D004
    private String employeeTypeId;         // ET001..ET004
    private double salary;
    private final String joiningDate;      // non-editable, format dd-MM-yyyy
    private String status;                 // Active / Inactive / Suspended

    public Employee(String employeeId, String name, int age, String gender, String email,
                     String mobile, String departmentId, String employeeTypeId,
                     double salary, String joiningDate, String status) {
        this.employeeId = employeeId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.email = email;
        this.mobile = mobile;
        this.departmentId = departmentId;
        this.employeeTypeId = employeeTypeId;
        this.salary = salary;
        this.joiningDate = joiningDate;
        this.status = status;
    }

    // ----- Getters -----
    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getEmail() { return email; }
    public String getMobile() { return mobile; }
    public String getDepartmentId() { return departmentId; }
    public String getEmployeeTypeId() { return employeeTypeId; }
    public double getSalary() { return salary; }
    public String getJoiningDate() { return joiningDate; }
    public String getStatus() { return status; }

    // ----- Editable-field setters only (FR-008: Email, Mobile, Department, Salary, Status) -----
    public void setEmail(String email) { this.email = email; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setStatus(String status) { this.status = status; }

    /**
     * Returns a readable multi-line summary of the employee (FR-007).
     */
    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("------------------------------------------------------\n");
        sb.append(String.format(" Employee ID       : %s%n", employeeId));
        sb.append(String.format(" Name              : %s%n", name));
        sb.append(String.format(" Age               : %d%n", age));
        sb.append(String.format(" Gender            : %s%n", gender));
        sb.append(String.format(" Email             : %s%n", email));
        sb.append(String.format(" Mobile            : %s%n", mobile));
        sb.append(String.format(" Department        : %s%n", MasterData.getDepartmentName(departmentId)));
        sb.append(String.format(" Employee Type     : %s%n", MasterData.getEmployeeTypeName(employeeTypeId)));
        sb.append(String.format(" Salary            : %.2f%n", salary));
        sb.append(String.format(" Joining Date      : %s%n", joiningDate));
        sb.append(String.format(" Employment Status : %s%n", status));
        sb.append("------------------------------------------------------");
        return sb.toString();
    }

    /**
     * One-line summary, used in search results and removal confirmation.
     */
    @Override
    public String toString() {
        return String.format("%-8s | %-20s | %-22s | %-12s | %-9s",
                employeeId, name, MasterData.getDepartmentName(departmentId),
                MasterData.getEmployeeTypeName(employeeTypeId), status);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Employee)) return false;
        Employee other = (Employee) obj;
        return this.employeeId.equalsIgnoreCase(other.employeeId);
    }

    @Override
    public int hashCode() {
        return employeeId.toUpperCase().hashCode();
    }
}
