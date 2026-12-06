package com.portfolio.jobmatching.model;

import java.util.Set;

public record Job(
    long id,
    String title,
    String company,
    Set<String> requiredSkills,
    String minEducation,
    String location,
    String category,
    int minExperience) {
  public Job {
    requiredSkills = Set.copyOf(requiredSkills);
  }
}
