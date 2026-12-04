package com.gzu.ctts.common.context;

import com.gzu.ctts.entity.User;

public class CurrentUserContext {

    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();

    public static void set(User user) {
        CURRENT_USER.set(user);
    }

    public static User get() {
        return CURRENT_USER.get();
    }

    public static Long getUserId() {
        User u = get();
        return u == null ? null : u.getId();
    }

    public static String getUsername() {
        User u = get();
        return u == null ? null : u.getUsername();
    }

    public static String getRole() {
        User u = get();
        if (u == null || u.getRoles() == null || u.getRoles().isEmpty())
            return null;
        return u.getRoles().get(0).getRoleName();
    }

    public static void remove() {
        CURRENT_USER.remove();
    }

    private CurrentUserContext() {}
}