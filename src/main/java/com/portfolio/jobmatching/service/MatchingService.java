package com.portfolio.jobmatching.service;

import com.portfolio.jobmatching.model.*;
import java.util.*;

public final class MatchingService {
  public List<JobMatch> recommend(CandidateProfile profile, List<Job> jobs) {
    CandidateProfile valid = ValidationService.profile(profile);
    return jobs.stream()
        .map(j -> new JobMatch(j, score(valid, j)))
        .sorted(
            Comparator.comparingInt(JobMatch::score)
                .reversed()
                .thenComparingLong(m -> m.job().id()))
        .limit(5)
        .toList();
  }

  public int score(CandidateProfile p, Job j) {
    Set<String> skills = ValidationService.normalized(p.skills()),
        required = ValidationService.normalized(j.requiredSkills());
    long matched = required.stream().filter(skills::contains).count();
    int score = required.isEmpty() ? 0 : (int) ((double) matched / required.size() * 40);
    String edu = p.education(), min = j.minEducation();
    if (min.equals(edu)
        || edu.contains("Master")
        || edu.contains("PhD")
        || (edu.contains("Bachelor") && min.contains("Diploma"))) score += 20;
    else if (edu.contains("Diploma") && min.contains("Bachelor")) score += 10;
    String pref = p.preferredJob(),
        lower = pref.toLowerCase(Locale.ROOT),
        title = j.title().toLowerCase(Locale.ROOT);
    if (!lower.isBlank() && (title.contains(lower) || lower.contains(title))) score += 20;
    else if (!lower.isBlank()
        && (j.category().toLowerCase(Locale.ROOT).contains(lower)
            || (j.category().contains("IT") && pref.contains("Developer")))) score += 10;
    String location = p.location().strip();
    if (j.location().equalsIgnoreCase(location)
        || location.toLowerCase(Locale.ROOT).contains("any")
        || location.toLowerCase(Locale.ROOT).contains("remote")) score += 10;
    if (p.experience() >= j.minExperience()) score += 10;
    else if (p.experience() >= j.minExperience() - 1) score += 5;
    return Math.min(score, 100);
  }

  public static String label(int score) {
    if (score >= 80) return "Strong Match";
    if (score >= 60) return "Good Match";
    if (score >= 40) return "Partial Match";
    return "Limited Match";
  }
}
