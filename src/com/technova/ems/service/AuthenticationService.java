package com.technova.ems.service;

import com.technova.ems.model.User;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Handles user authentication: login, attempt validation and logout
 * (FR-002, FR-003, FR-004). At least one valid user is always available
 * (Section 5 business rule), so the map is preloaded at startup.
 */
public class AuthenticationService {

    // Configurable maximum unsuccessful login attempts (FR-003).
    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private final Map<String, User> users;
    private String loggedInUser;

    public AuthenticationService() {
        // Preloaded HR users so access is always possible (Section 5 business rule).
        this.users = new LinkedHashMap<>();
        users.put("sumeet", new User("sumeet", "sumeet123"));
        users.put("hr.exec", new User("hr.exec", "hr@123"));
        this.loggedInUser = null;
    }

    /**
     * Runs the login loop. Returns true if login succeeded, false if the
     * application should close because the attempt limit was exceeded.
     */
    public boolean login(Scanner scanner) {
        int attempts = 0;

        while (attempts < MAX_LOGIN_ATTEMPTS) {
            System.out.println("\n===================== LOGIN =====================");
            System.out.print(" Username : ");
            String username = scanner.nextLine().trim();
            System.out.print(" Password : ");
            String password = scanner.nextLine().trim();

            if (username.isEmpty() || password.isEmpty()) {
                attempts++;
                System.out.println(" [ERROR] Username and Password are mandatory.");
                System.out.println(" Attempts remaining: " + (MAX_LOGIN_ATTEMPTS - attempts));
                continue;
            }

            if (authenticate(username, password)) {
                loggedInUser = username;
                System.out.println(" [SUCCESS] Login successful. Welcome, " + username + "!");
                return true;
            } else {
                attempts++;
                System.out.println(" [ERROR] Invalid username or password.");
                if (attempts < MAX_LOGIN_ATTEMPTS) {
                    System.out.println(" Attempts remaining: " + (MAX_LOGIN_ATTEMPTS - attempts));
                }
            }
        }

        System.out.println("\n [FAILED] Maximum login attempts (" + MAX_LOGIN_ATTEMPTS + ") exceeded.");
        System.out.println(" The application will now close for security reasons.");
        return false;
    }

    private boolean authenticate(String username, String password) {
        User u = users.get(username);
        return u != null && u.matches(username, password);
    }

    public void logout() {
        System.out.println("\n [INFO] Logging out user '" + loggedInUser + "'. Returning to Login screen.");
        loggedInUser = null;
    }

    public boolean isLoggedIn() {
        return loggedInUser != null;
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }
}
