package com.portfolio.jobmatching;

import static org.junit.jupiter.api.Assertions.*;

import com.portfolio.jobmatching.database.Database;
import com.portfolio.jobmatching.repository.UserRepository;
import com.portfolio.jobmatching.security.PasswordHasher;
import com.portfolio.jobmatching.service.AuthenticationService;
import java.nio.file.Path;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class AuthenticationServiceTest {
  @TempDir Path dir;
  AuthenticationService auth;
  UserRepository users;

  @BeforeEach
  void setup() throws Exception {
    var db = new Database(dir.resolve("auth.db"));
    db.initialize();
    users = new UserRepository(db);
    auth = new AuthenticationService(users, new PasswordHasher());
  }

  @Test
  void registrationStoresOnlyHashAndTrimsIdentity() throws Exception {
    char[] p = " DemoPassword! ".toCharArray();
    var u = auth.register(" Demo Candidate ", " demo ", " demo@example.com ", p, p);
    assertEquals("Demo Candidate", u.fullname());
    assertEquals("demo", u.username());
    assertEquals("demo@example.com", u.email());
    var hash = users.passwordHash(u.id());
    assertTrue(hash.startsWith("$2"));
    assertFalse(hash.contains("DemoPassword"));
    assertEquals(u, auth.login(" demo ", p).orElseThrow());
    assertTrue(auth.login("demo", "DemoPassword!".toCharArray()).isEmpty());
  }

  @Test
  void invalidCredentialsReturnEmpty() throws Exception {
    char[] p = "SyntheticPassword!".toCharArray();
    auth.register("Demo", "demo", "demo@example.com", p, p);
    assertTrue(auth.login("demo", "wrong".toCharArray()).isEmpty());
    assertTrue(auth.login("absent", p).isEmpty());
  }

  @Test
  void duplicateRegistrationAndInjectionRejected() throws Exception {
    char[] p = "SyntheticPassword!".toCharArray();
    auth.register("Demo", "demo", "demo@example.com", p, p);
    assertThrows(
        IllegalArgumentException.class,
        () -> auth.register("Other", " demo ", "other@example.com", p, p));
    assertTrue(auth.login("' OR 1=1 --", p).isEmpty());
  }

  @Test
  void invalidRegistrationDoesNotCreateAccount() throws Exception {
    char[] p = "short".toCharArray();
    assertThrows(IllegalArgumentException.class, () -> auth.register("Demo", "demo", "bad", p, p));
    assertTrue(users.findByUsername("demo").isEmpty());
  }
}
