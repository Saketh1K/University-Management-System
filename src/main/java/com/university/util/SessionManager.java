package com.university.util;

import com.university.model.User;

public class SessionManager {
    private static User currentUser;

    public static void login(User user) {
        currentUser = user;
        System.out.println("User " + user.getUsername() + " logged in.");
    }

    public static void logout() {
        if (currentUser != null) {
            System.out.println("User " + currentUser.getUsername() + " logged out.");
        }
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}
