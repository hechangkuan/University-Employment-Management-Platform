package com.campus.recruitment.security.auth;

public class UserContextHolder {

    private static final ThreadLocal<UserContext> contextHolder = new ThreadLocal<>();

    public static void set(UserContext userContext) {
        contextHolder.set(userContext);
    }

    public static UserContext get() {
        return contextHolder.get();
    }

    public static Long getUserId() {
        UserContext ctx = contextHolder.get();
        return ctx != null ? ctx.getUserId() : null;
    }

    public static Integer getRoleType() {
        UserContext ctx = contextHolder.get();
        return ctx != null ? ctx.getRoleType() : null;
    }

    public static void clear() {
        contextHolder.remove();
    }
}
