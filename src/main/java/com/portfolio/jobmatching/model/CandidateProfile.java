package com.portfolio.jobmatching.model;

import java.util.Set;

public record CandidateProfile(
    long userId,
    String name,
    int age,
    String education,
    Set<String> skills,
    int experience,
    String preferredJob,
    String location,
    Set<String> languages) {
  public CandidateProfile {
    skills = Set.copyOf(skills);
    languages = Set.copyOf(languages);
  }
}
