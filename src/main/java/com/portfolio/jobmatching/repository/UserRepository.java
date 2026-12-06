package com.portfolio.jobmatching.repository;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.User;
import java.sql.*;
import java.util.Optional;

public final class UserRepository {
  private final Database database;

  public UserRepository(Database database) {
    this.database = database;
  }

  public User create(String name, String username, String email, String hash) throws SQLException {
    try (Connection c = database.connect();
        PreparedStatement s =
            c.prepareStatement(
                "INSERT INTO users(fullname,username,email,password_hash) VALUES(?,?,?,?)")) {
      s.setString(1, name);
      s.setString(2, username);
      s.setString(3, email);
      s.setString(4, hash);
      s.executeUpdate();
      try (Statement q = c.createStatement();
          ResultSet r = q.executeQuery("SELECT last_insert_rowid()")) {
        return new User(r.getLong(1), name, username, email);
      }
    }
  }

  public Optional<User> findByUsername(String username) throws SQLException {
    try (Connection c = database.connect();
        PreparedStatement s =
            c.prepareStatement("SELECT id,fullname,username,email FROM users WHERE username=?")) {
      s.setString(1, username);
      try (ResultSet r = s.executeQuery()) {
        return r.next()
            ? Optional.of(
                new User(
                    r.getLong("id"),
                    r.getString("fullname"),
                    r.getString("username"),
                    r.getString("email")))
            : Optional.empty();
      }
    }
  }

  public String passwordHash(long id) throws SQLException {
    try (Connection c = database.connect();
        PreparedStatement s = c.prepareStatement("SELECT password_hash FROM users WHERE id=?")) {
      s.setLong(1, id);
      try (ResultSet r = s.executeQuery()) {
        return r.next() ? r.getString(1) : null;
      }
    }
  }
}
