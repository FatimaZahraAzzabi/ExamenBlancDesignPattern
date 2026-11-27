package net.fz.security;

public final class SecurityContext {

    private static final ThreadLocal<User> CURRENT = new ThreadLocal<>();

    private SecurityContext() { }

    public static User currentUser() { return CURRENT.get(); }
    static void set(User user) { CURRENT.set(user); }
    public static void logout() { CURRENT.remove(); }
}
