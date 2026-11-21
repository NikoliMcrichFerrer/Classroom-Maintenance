package data;

import model.User;

/** Who is logged in right now. Use Session.getUser() anywhere. */
public final class Session {
    private static User current;
    private Session() {}
    public static void login(User u) { current = u; }
    public static void logout() { current = null; }
    public static User getUser() { return current; }
}