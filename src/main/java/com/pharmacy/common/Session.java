package com.pharmacy.common;

import com.pharmacy.user.User;

public class Session {
  private static User current;

  public static void login(User u) { current = u; }
  public static void logout()      { current = null; }
  public static boolean isLoggedIn() { return current != null; }
  public static User getCurrentUser() { return current; }

  public static void requireRole(Role r) {
    if (current == null || current.getRole() != r)
      throw new SecurityException("Access denied");
  }
}