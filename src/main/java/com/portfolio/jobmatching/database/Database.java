package com.portfolio.jobmatching.database;

import java.nio.file.*;
import java.sql.*;

/** One connection factory and one transactional, non-destructive initialization path. */
public final class Database {
  private final Path path;

  public Database(Path path) {
    this.path = path.toAbsolutePath().normalize();
  }

  public static Database application() {
    return new Database(
        Path.of(
            System.getProperty(
                "jobmatching.db",
                Path.of(System.getProperty("user.home"), ".job-matching-desktop", "portfolio.db")
                    .toString())));
  }

  public Connection connect() throws SQLException {
    Connection c = DriverManager.getConnection("jdbc:sqlite:" + path);
    try (Statement s = c.createStatement()) {
      s.execute("PRAGMA foreign_keys = ON");
      s.execute("PRAGMA busy_timeout = 5000");
    } catch (SQLException e) {
      c.close();
      throw e;
    }
    return c;
  }

  public void initialize() throws SQLException {
    try {
      Files.createDirectories(path.getParent());
    } catch (java.io.IOException e) {
      throw new SQLException("Cannot create application data directory", e);
    }
    try (Connection c = connect();
        Statement s = c.createStatement()) {
      // Refuse any pre-existing schema other than this application's version.
      int version;
      try (ResultSet r = s.executeQuery("PRAGMA user_version")) {
        version = r.getInt(1);
      }
      if (version == 1) return;
      if (version != 0) throw new SQLException("Unsupported database version");
      try (ResultSet r =
          s.executeQuery(
              "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name NOT LIKE"
                  + " 'sqlite_%'")) {
        if (r.getInt(1) > 0)
          throw new SQLException(
              "Existing database is not the portfolio schema. Choose a fresh database path.");
      }
      c.setAutoCommit(false);
      try {
        s.execute(
            "CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, fullname TEXT NOT NULL,"
                + " username TEXT NOT NULL UNIQUE, email TEXT NOT NULL, password_hash TEXT NOT"
                + " NULL)");
        s.execute(
            "CREATE TABLE profiles (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL"
                + " UNIQUE REFERENCES users(id) ON DELETE RESTRICT, name TEXT NOT NULL, age INTEGER"
                + " NOT NULL CHECK(age BETWEEN 1 AND 120), education TEXT NOT NULL, skills TEXT NOT"
                + " NULL, experience INTEGER NOT NULL CHECK(experience BETWEEN 0 AND 80),"
                + " preferred_job TEXT NOT NULL, location TEXT NOT NULL, languages TEXT NOT NULL)");
        s.execute(
            "CREATE TABLE jobs (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, company"
                + " TEXT NOT NULL, required_skills TEXT NOT NULL, min_education TEXT NOT NULL,"
                + " location TEXT NOT NULL, category TEXT NOT NULL, min_experience INTEGER NOT NULL"
                + " CHECK(min_experience>=0))");
        seedJobs(c);
        s.execute("PRAGMA user_version = 1");
        c.commit();
      } catch (SQLException e) {
        c.rollback();
        throw e;
      }
    }
  }

  private void seedJobs(Connection c) throws SQLException {
    Object[][] jobs = {
      {
        "Software Developer",
        "ABC Tech",
        "Java,SQL,Git,C++",
        "Bachelor's Degree",
        "Bangkok",
        "IT / Software",
        1
      },
      {
        "Data Analyst",
        "Smart Data",
        "Python,SQL,Excel",
        "Bachelor's Degree",
        "Chiang Mai",
        "Data / Analytics",
        2
      },
      {"UI/UX Designer", "Creative Studio", "Figma,Photoshop", "Diploma", "Bangkok", "Design", 0},
      {
        "Web Developer",
        "WebCore Digital",
        "JavaScript,HTML/CSS,React",
        "Bachelor's Degree",
        "Bangkok",
        "IT / Software",
        1
      },
      {
        "Project Manager",
        "Global Corp",
        "Communication,Excel",
        "Master's Degree",
        "Phuket",
        "Management",
        5
      },
      {
        "Backend Engineer",
        "CloudSys",
        "Java,Node.js,AWS,SQL",
        "Bachelor's Degree",
        "Bangkok",
        "IT / Software",
        3
      },
      {
        "Full Stack Developer",
        "Tech Solutions",
        "JavaScript,React,Node.js,SQL",
        "Bachelor's Degree",
        "Bangkok",
        "IT / Software",
        2
      },
      {
        "System Analyst",
        "Enterprise Systems",
        "SQL,Communication",
        "Bachelor's Degree",
        "Bangkok",
        "IT / Software",
        2
      },
      {"QA Engineer", "Quality First", "Java,Python", "Diploma", "Chiang Mai", "IT / Software", 1}
    };
    try (PreparedStatement s =
        c.prepareStatement(
            "INSERT INTO"
                + " jobs(title,company,required_skills,min_education,location,category,min_experience)"
                + " VALUES(?,?,?,?,?,?,?)")) {
      for (Object[] job : jobs) {
        for (int i = 0; i < 7; i++) s.setObject(i + 1, job[i]);
        s.addBatch();
      }
      s.executeBatch();
    }
  }
}
