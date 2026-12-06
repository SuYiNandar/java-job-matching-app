package com.portfolio.jobmatching.service;

import com.portfolio.jobmatching.model.User;
import com.portfolio.jobmatching.repository.UserRepository;
import com.portfolio.jobmatching.security.PasswordHasher;
import java.sql.SQLException;
import java.util.Optional;

public final class AuthenticationService {
  private final UserRepository users;
  private final PasswordHasher hasher;

  public AuthenticationService(UserRepository users, PasswordHasher hasher) {
    this.users = users;
    this.hasher = hasher;
  }

  public User register(
      String name, String username, String email, char[] password, char[] confirmation)
      throws SQLException {
    ValidationService.registration(name, username, email, password, confirmation);
    if (users.findByUsername(username.strip()).isPresent())
      throw new IllegalArgumentException("Username already exists.");
    try {
      return users.create(name.strip(), username.strip(), email.strip(), hasher.hash(password));
    } catch (SQLException e) {
      if (e.getErrorCode() == 19) throw new IllegalArgumentException("Username already exists.");
      throw e;
    }
  }

  public Optional<User> login(String username, char[] password) throws SQLException {
    String clean = ValidationService.required(username, "Username", 50);
    if (password == null || password.length == 0)
      throw new IllegalArgumentException("Password is required.");
    if (new String(password).getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      return Optional.empty();
    Optional<User> user = users.findByUsername(clean);
    return user.isPresent() && hasher.verify(password, users.passwordHash(user.get().id()))
        ? user
        : Optional.empty();
  }
}
