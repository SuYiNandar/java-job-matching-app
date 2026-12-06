package com.portfolio.jobmatching.repository;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.Job;
import java.sql.*;
import java.util.*;

public final class JobRepository {
  private final Database database;

  public JobRepository(Database database) {
    this.database = database;
  }

  public List<Job> findAll() throws SQLException {
    List<Job> jobs = new ArrayList<>();
    try (Connection c = database.connect();
        Statement s = c.createStatement();
        ResultSet r = s.executeQuery("SELECT * FROM jobs ORDER BY id")) {
      while (r.next())
        jobs.add(
            new Job(
                r.getLong("id"),
                r.getString("title"),
                r.getString("company"),
                ProfileRepository.tokens(r.getString("required_skills")),
                r.getString("min_education"),
                r.getString("location"),
                r.getString("category"),
                r.getInt("min_experience")));
    }
    return jobs;
  }
}
