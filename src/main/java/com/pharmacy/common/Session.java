package com.pharmacy.common;

import com.pharmacy.user.UserModel;
import com.pharmacy.user.Role;

public class Session {
  private static UserModel current;

  public static void login(UserModel u) { current = u; }
  public static void logout()      { current = null; }
  public static boolean isLoggedIn() { return current != null; }
  public static UserModel getCurrentUser() { return current; }

  public static void requireRole(Role r) {
    if (current == null || current.getRole() != r)
      throw new SecurityException("Access denied");
  }
  
}