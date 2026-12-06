package com.portfolio.jobmatching;

import static org.junit.jupiter.api.Assertions.*;

import com.portfolio.jobmatching.model.CandidateProfile;
import com.portfolio.jobmatching.service.ValidationService;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ValidationServiceTest {
  @ParameterizedTest
  @ValueSource(
      strings = {"", " ", "no-at", "a@", "@example.com", "a b@example.com", "a@example..com"})
  void invalidEmails(String email) {
    char[] p = "SyntheticPassword!".toCharArray();
    assertThrows(
        IllegalArgumentException.class,
        () -> ValidationService.registration("Demo", "demo", email, p, p));
  }

  @Test
  void passwordBoundariesAndConfirmation() {
    for (String text : new String[] {"short", "        ", "a".repeat(73), "界".repeat(25)}) {
      char[] p = text.toCharArray();
      assertThrows(
          IllegalArgumentException.class,
          () -> ValidationService.registration("Demo", "demo", "demo@example.com", p, p));
    }
    char[] p = "a".repeat(72).toCharArray();
    assertDoesNotThrow(
        () -> ValidationService.registration("Demo", "demo", "demo@example.com", p, p));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            ValidationService.registration(
                "Demo", "demo", "demo@example.com", p, "different".toCharArray()));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "-1", "1.5", "abc", "81", "999999999999999"})
  void invalidExperience(String text) {
    assertThrows(
        IllegalArgumentException.class, () -> ValidationService.number(text, "Experience", 0, 80));
  }

  @Test
  void numericBoundaries() {
    assertEquals(0, ValidationService.number(" 0 ", "Experience", 0, 80));
    assertEquals(80, ValidationService.number("80", "Experience", 0, 80));
    assertEquals(120, ValidationService.number("120", "Age", 1, 120));
    assertThrows(
        IllegalArgumentException.class, () -> ValidationService.number("0", "Age", 1, 120));
  }

  @Test
  void requiredWhitespaceAndLengths() {
    assertThrows(
        IllegalArgumentException.class, () -> ValidationService.required("  ", "Name", 100));
    assertThrows(
        IllegalArgumentException.class,
        () -> ValidationService.required("a".repeat(101), "Name", 100));
    assertEquals("Demo", ValidationService.required(" Demo ", "Name", 100));
  }

  CandidateProfile profile(Set<String> skills, Set<String> languages) {
    return new CandidateProfile(
        1,
        " Demo ",
        25,
        "Bachelor's Degree",
        skills,
        2,
        "Software Developer",
        " Bangkok ",
        languages);
  }

  @Test
  void profileCanonicalizesTokensAndWhitespace() {
    var p =
        ValidationService.profile(profile(Set.of(" java ", "SQL"), Set.of(" english ", "THAI")));
    assertEquals(Set.of("Java", "SQL"), p.skills());
    assertEquals("Demo", p.name());
    assertEquals("Bangkok", p.location());
  }

  @Test
  void profileRequiresValidChoicesAndTwoDistinctLanguages() {
    assertThrows(IllegalArgumentException.class, () -> ValidationService.profile(null));
    assertThrows(
        IllegalArgumentException.class,
        () -> ValidationService.profile(profile(Set.of(), Set.of("English", "Thai"))));
    assertThrows(
        IllegalArgumentException.class,
        () -> ValidationService.profile(profile(Set.of("Unknown"), Set.of("English", "Thai"))));
    assertThrows(
        IllegalArgumentException.class,
        () -> ValidationService.profile(profile(Set.of("Java"), Set.of("English", " english "))));
  }
}
