package com.technova.ems.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Reusable field-level validation rules (Section 9.1).
 */
public class ValidationUtil {

    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 60;

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private static final String MOBILE_REGEX = "^[6-9][0-9]{9}$"; // 10-digit mobile number

    public static boolean isValidName(String name) {
        if (name == null) return false;
        String trimmed = name.trim();
        return !trimmed.isEmpty() && trimmed.matches("^[A-Za-z][A-Za-z ]{1,49}$");
    }

    public static boolean isValidAge(int age) {
        return age >= MIN_AGE && age <= MAX_AGE;
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.trim().matches(EMAIL_REGEX);
    }

    public static boolean isValidMobile(String mobile) {
        return mobile != null && mobile.trim().matches(MOBILE_REGEX);
    }

    public static boolean isValidSalary(double salary) {
        return salary > 0;
    }

    /** Accepts dates in dd-MM-yyyy format and rejects impossible calendar dates. */
    public static boolean isValidDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        sdf.setLenient(false);
        try {
            Date parsed = sdf.parse(dateStr.trim());
            return !parsed.after(new Date()); // joining date cannot be in the future
        } catch (ParseException e) {
            return false;
        }
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
