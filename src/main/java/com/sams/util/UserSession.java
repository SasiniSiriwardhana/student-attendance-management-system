package com.sams.util;

import com.sams.entity.Lecturer;
import com.sams.entity.User;

public class UserSession {
    private static User currentUser;
    private static Lecturer currentLecturer;

    private UserSession() {}

    public static void setSession(User user, Lecturer lecturer) {
        currentUser = user;
        currentLecturer = lecturer;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static Lecturer getCurrentLecturer() {
        return currentLecturer;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void clear() {
        currentUser = null;
        currentLecturer = null;
    }
}
