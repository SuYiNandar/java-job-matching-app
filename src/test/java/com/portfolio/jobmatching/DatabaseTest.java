package com.portfolio.jobmatching;

import static org.junit.jupiter.api.Assertions.*;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.repository.*;
import com.portfolio.jobmatching.security.PasswordHasher;
import java.nio.file.Path;
import java.sql.*;
import java.util.Set;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class DatabaseTest {
  @TempDir Path dir;
  Database db;

  @BeforeEach
  void setup() throws Exception {
    db = new Database(dir.resolve("test.db"));
    db.initialize();
  }

  CandidateProfile profile(long id) {
    return new CandidateProfile(
        id,
        "Demo Candidate",
        25,
        "Bachelor's Degree",
        Set.of("Java", "SQL"),
        1,
        "Software Developer",
        "Bangkok",
        Set.of("English", "Thai"));
  }

  @Test
  void seedsOnlyNineJobs() throws Exception {
    assertEquals(9, new JobRepository(db).findAll().size());
    try (var c = db.connect();
        var s = c.createStatement()) {
      for (String table : new String[] {"users", "profiles"})
        try (var r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
          assertEquals(0, r.getInt(1));
        }
    }
  }

  @Test
  void repeatedInitializationPreservesRecords() throws Exception {
    var users = new UserRepository(db);
    var u = users.create("Demo", "demo", "demo@example.com", "hash");
    new ProfileRepository(db).save(profile(u.id()));
    try (var c = db.connect();
        var s = c.createStatement()) {
      s.executeUpdate("UPDATE jobs SET company='Edited Company' WHERE id=1");
    }
    db.initialize();
    assertEquals(u, users.findByUsername("demo").orElseThrow());
    assertTrue(new ProfileRepository(db).findByUserId(u.id()).isPresent());
    assertEquals("Edited Company", new JobRepository(db).findAll().getFirst().company());
    assertEquals(9, new JobRepository(db).findAll().size());
  }

  @Test
  void profileIsolationAndUpsert() throws Exception {
    var users = new UserRepository(db);
    var a = users.create("Same Name", "a", "a@example.com", "hash");
    var b = users.create("Same Name", "b", "b@example.com", "hash");
    var profiles = new ProfileRepository(db);
    profiles.save(profile(a.id()));
    profiles.save(profile(a.id()));
    assertTrue(profiles.findByUserId(a.id()).isPresent());
    assertTrue(profiles.findByUserId(b.id()).isEmpty());
    try (var c = db.connect();
        var s = c.createStatement();
        var r = s.executeQuery("SELECT COUNT(*) FROM profiles")) {
      assertEquals(1, r.getInt(1));
    }
  }

  @Test
  void foreignKeysOnEveryConnection() throws Exception {
    for (int i = 0; i < 2; i++)
      try (var c = db.connect();
          var s = c.createStatement();
          var r = s.executeQuery("PRAGMA foreign_keys")) {
        assertEquals(1, r.getInt(1));
      }
    assertThrows(SQLException.class, () -> new ProfileRepository(db).save(profile(999)));
  }

  @Test
  void duplicateUsernamesRejected() throws Exception {
    var users = new UserRepository(db);
    users.create("Demo", "same", "demo@example.com", "hash");
    assertThrows(
        SQLException.class, () -> users.create("Other", "same", "other@example.com", "hash"));
  }

  @Test
  void refusesUnknownDatabaseWithoutChangingIt() throws Exception {
    var other = new Database(dir.resolve("legacy.db"));
    try (var c = other.connect();
        var s = c.createStatement()) {
      s.execute("CREATE TABLE original(value TEXT)");
      s.execute("INSERT INTO original VALUES('keep')");
    }
    assertThrows(SQLException.class, other::initialize);
    try (var c = other.connect();
        var s = c.createStatement();
        var r = s.executeQuery("SELECT value FROM original")) {
      assertEquals("keep", r.getString(1));
    }
  }

  @Test
  void bcryptUsesSaltAndVerifies() {
    var h = new PasswordHasher();
    char[] p = "SyntheticPass123!".toCharArray();
    var hash = h.hash(p);
    assertNotEquals(new String(p), hash);
    assertNotEquals(hash, h.hash(p));
    assertTrue(h.verify(p, hash));
    assertFalse(h.verify("wrong".toCharArray(), hash));
  }

  @Test
  void databaseRejectsInvalidRangesAndRestrictsAccountDeletion() throws Exception {
    var user = new UserRepository(db).create("Demo", "range", "range@example.com", "hash");
    var profiles = new ProfileRepository(db);
    assertThrows(
        SQLException.class,
        () ->
            profiles.save(
                new CandidateProfile(
                    user.id(),
                    "Demo",
                    0,
                    "Diploma",
                    Set.of("Java"),
                    1,
                    "Software Developer",
                    "Bangkok",
                    Set.of("English", "Thai"))));
    profiles.save(profile(user.id()));
    try (var c = db.connect();
        var statement = c.prepareStatement("DELETE FROM users WHERE id=?")) {
      statement.setLong(1, user.id());
      assertThrows(SQLException.class, statement::executeUpdate);
    }
  }

  @Test
  void editingProfileKeepsOneRecordAndPersistsChanges() throws Exception {
    var user = new UserRepository(db).create("Demo", "edit", "edit@example.com", "hash");
    var profiles = new ProfileRepository(db);
    profiles.save(profile(user.id()));
    var updated =
        new CandidateProfile(
            user.id(),
            "Updated Candidate",
            30,
            "Diploma",
            Set.of("JavaScript"),
            4,
            "Data Analyst",
            "Chiang Mai",
            Set.of("English", "Japanese"));
    profiles.save(updated);
    assertEquals(updated, profiles.findByUserId(user.id()).orElseThrow());
  }
}
