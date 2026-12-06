package com.portfolio.jobmatching.repository;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.CandidateProfile;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public final class ProfileRepository {
  private final Database database;

  public ProfileRepository(Database database) {
    this.database = database;
  }

  public static Set<String> tokens(String text) {
    if (text == null) return Set.of();
    return Arrays.stream(text.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static String join(Set<String> values) {
    return String.join(",", new TreeSet<>(values));
  }

  public Optional<CandidateProfile> findByUserId(long userId) throws SQLException {
    try (Connection c = database.connect();
        PreparedStatement s = c.prepareStatement("SELECT * FROM profiles WHERE user_id=?")) {
      s.setLong(1, userId);
      try (ResultSet r = s.executeQuery()) {
        return r.next()
            ? Optional.of(
                new CandidateProfile(
                    userId,
                    r.getString("name"),
                    r.getInt("age"),
                    r.getString("education"),
                    tokens(r.getString("skills")),
                    r.getInt("experience"),
                    r.getString("preferred_job"),
                    r.getString("location"),
                    tokens(r.getString("languages"))))
            : Optional.empty();
      }
    }
  }

  public void save(CandidateProfile p) throws SQLException {
    String sql =
        "INSERT INTO"
            + " profiles(user_id,name,age,education,skills,experience,preferred_job,location,languages)"
            + " VALUES(?,?,?,?,?,?,?,?,?) ON CONFLICT(user_id) DO UPDATE SET"
            + " name=excluded.name,age=excluded.age,education=excluded.education,skills=excluded.skills,experience=excluded.experience,preferred_job=excluded.preferred_job,location=excluded.location,languages=excluded.languages";
    try (Connection c = database.connect();
        PreparedStatement s = c.prepareStatement(sql)) {
      s.setLong(1, p.userId());
      s.setString(2, p.name());
      s.setInt(3, p.age());
      s.setString(4, p.education());
      s.setString(5, join(p.skills()));
      s.setInt(6, p.experience());
      s.setString(7, p.preferredJob());
      s.setString(8, p.location());
      s.setString(9, join(p.languages()));
      s.executeUpdate();
    }
  }
}
