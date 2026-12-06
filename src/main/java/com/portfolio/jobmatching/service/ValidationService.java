package com.portfolio.jobmatching.service;

import com.portfolio.jobmatching.model.CandidateProfile;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/** Small shared validation policy used by both forms and services. */
public final class ValidationService {
  public static final List<String> EDUCATION =
      List.of("High School", "Diploma", "Bachelor's Degree", "Master's Degree", "PhD");
  public static final List<String> JOBS =
      List.of(
          "Software Developer", "Data Analyst", "UI/UX Designer", "Project Manager", "Marketing");
  public static final List<String> SKILLS =
      List.of(
          "Java",
          "Python",
          "SQL",
          "JavaScript",
          "HTML/CSS",
          "C++",
          "C#",
          "React",
          "Node.js",
          "AWS",
          "Git",
          "Excel",
          "Figma",
          "Photoshop",
          "Communication");
  public static final List<String> LANGUAGES =
      List.of(
          "English",
          "Thai",
          "Chinese",
          "Japanese",
          "Korean",
          "French",
          "German",
          "Spanish",
          "Myanmar",
          "Hindi",
          "Arabic",
          "Russian",
          "Vietnamese",
          "Malay",
          "Indonesian");

  private ValidationService() {}

  public static String required(String value, String label, int max) {
    if (value == null || value.isBlank())
      throw new IllegalArgumentException(label + " is required.");
    String clean = value.strip();
    if (clean.length() > max)
      throw new IllegalArgumentException(label + " must be at most " + max + " characters.");
    return clean;
  }

  public static void registration(
      String name, String username, String email, char[] password, char[] confirmation) {
    required(name, "Full name", 100);
    required(username, "Username", 50);
    String address = required(email, "Email", 254);
    if (!address.matches("^[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+$"))
      throw new IllegalArgumentException("Enter a valid email address.");
    if (password == null || password.length < 8 || new String(password).isBlank())
      throw new IllegalArgumentException(
          "Password must contain at least 8 characters and cannot be blank.");
    if (new String(password).getBytes(StandardCharsets.UTF_8).length > 72)
      throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes.");
    if (!Arrays.equals(password, confirmation))
      throw new IllegalArgumentException("Passwords do not match.");
  }

  public static int number(String text, String label, int min, int max) {
    String clean = required(text, label, 10);
    try {
      int value = Integer.parseInt(clean);
      if (value >= min && value <= max) return value;
    } catch (NumberFormatException ignored) {
    }
    throw new IllegalArgumentException(
        label + " must be a whole number from " + min + " to " + max + ".");
  }

  public static Set<String> normalized(Set<String> values) {
    return values.stream()
        .map(s -> s.strip().toLowerCase(Locale.ROOT))
        .filter(s -> !s.isEmpty())
        .collect(Collectors.toSet());
  }

  private static Set<String> choices(
      Set<String> values, List<String> allowed, String label, int minimum) {
    if (values == null) throw new IllegalArgumentException(label + " are required.");
    Set<String> normalized = normalized(values);
    if (normalized.size() < minimum || !normalized(new HashSet<>(allowed)).containsAll(normalized))
      throw new IllegalArgumentException("Select at least " + minimum + " valid " + label + ".");
    return allowed.stream()
        .filter(v -> normalized.contains(v.toLowerCase(Locale.ROOT)))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  public static CandidateProfile profile(CandidateProfile p) {
    if (p == null || p.userId() <= 0)
      throw new IllegalArgumentException("Save a valid candidate profile before finding matches.");
    String name = required(p.name(), "Name", 100),
        location = required(p.location(), "Location", 100);
    if (p.age() < 1 || p.age() > 120)
      throw new IllegalArgumentException("Age must be from 1 to 120.");
    if (p.experience() < 0 || p.experience() > 80)
      throw new IllegalArgumentException("Experience must be from 0 to 80.");
    if (!EDUCATION.contains(p.education()) || !JOBS.contains(p.preferredJob()))
      throw new IllegalArgumentException("Select a valid education and preferred job.");
    return new CandidateProfile(
        p.userId(),
        name,
        p.age(),
        p.education(),
        choices(p.skills(), SKILLS, "skills", 1),
        p.experience(),
        p.preferredJob(),
        location,
        choices(p.languages(), LANGUAGES, "languages", 2));
  }
}
