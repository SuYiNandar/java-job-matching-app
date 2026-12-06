package com.portfolio.jobmatching;

import static org.junit.jupiter.api.Assertions.*;

import com.portfolio.jobmatching.model.*;
import com.portfolio.jobmatching.service.MatchingService;
import java.util.*;
import org.junit.jupiter.api.Test;

class MatchingServiceTest {
  MatchingService service = new MatchingService();

  CandidateProfile p(String edu, Set<String> skills, int exp, String pref, String loc) {
    return new CandidateProfile(
        1, "Demo", 25, edu, skills, exp, pref, loc, Set.of("English", "Thai"));
  }

  Job j(
      long id, Set<String> skills, String edu, int exp, String title, String category, String loc) {
    return new Job(id, title, "Fictional Company", skills, edu, loc, category, exp);
  }

  Job developer() {
    return j(
        1,
        Set.of("Java", "SQL", "Git", "C++"),
        "Bachelor's Degree",
        1,
        "Software Developer",
        "IT / Software",
        "Bangkok");
  }

  @Test
  void fullAndPartialWeightedScores() {
    assertEquals(
        100,
        service.score(
            p(
                "Bachelor's Degree",
                Set.of("Java", "SQL", "Git", "C++"),
                1,
                "Software Developer",
                "Bangkok"),
            developer()));
    assertEquals(
        80,
        service.score(
            p("Bachelor's Degree", Set.of("Java", "SQL"), 1, "Software Developer", "Bangkok"),
            developer()));
  }

  @Test
  void exactSkillsDoNotConfuseJavaScriptWithJava() {
    var job = j(1, Set.of("Java"), "Bachelor's Degree", 5, "Other", "Other", "Elsewhere");
    assertEquals(
        0, service.score(p("High School", Set.of("JavaScript"), 0, "Marketing", "Bangkok"), job));
    assertEquals(
        40, service.score(p("High School", Set.of(" JAVA "), 0, "Marketing", "Bangkok"), job));
  }

  @Test
  void skillsUseDistinctTokensAndIntegerTruncation() {
    var job =
        j(1, Set.of("Java", "SQL", "Git"), "Bachelor's Degree", 5, "Other", "Other", "Elsewhere");
    assertEquals(
        13, service.score(p("High School", Set.of("Java"), 0, "Marketing", "Bangkok"), job));
  }

  @Test
  void educationRulesRemainUnchanged() {
    var job = j(1, Set.of(), "Bachelor's Degree", 5, "Other", "Other", "Elsewhere");
    assertEquals(10, service.score(p("Diploma", Set.of(), 0, "Marketing", "Bangkok"), job));
    for (String edu : List.of("Bachelor's Degree", "Master's Degree", "PhD"))
      assertEquals(20, service.score(p(edu, Set.of(), 0, "Marketing", "Bangkok"), job));
    var diploma = j(1, Set.of(), "Diploma", 5, "Other", "Other", "Elsewhere");
    assertEquals(
        20, service.score(p("Bachelor's Degree", Set.of(), 0, "Marketing", "Bangkok"), diploma));
  }

  @Test
  void preferenceRulesRemainUnchanged() {
    var job =
        j(1, Set.of(), "Master's Degree", 5, "Software Developer", "IT / Software", "Elsewhere");
    assertEquals(
        20, service.score(p("High School", Set.of(), 0, "Software Developer", "Bangkok"), job));
    var related =
        j(1, Set.of(), "Master's Degree", 5, "Backend Engineer", "IT / Software", "Elsewhere");
    assertEquals(
        10, service.score(p("High School", Set.of(), 0, "Software Developer", "Bangkok"), related));
  }

  @Test
  void locationAndExperiencePartialCredit() {
    var job = j(1, Set.of(), "Master's Degree", 2, "Other", "Other", "Bangkok");
    assertEquals(15, service.score(p("High School", Set.of(), 1, "Marketing", " bangkok "), job));
    for (String loc : List.of("any", "Remote"))
      assertEquals(20, service.score(p("High School", Set.of(), 2, "Marketing", loc), job));
    assertEquals(0, service.score(p("High School", Set.of(), 0, "Marketing", "Phuket"), job));
  }

  @Test
  void descendingTopFiveWithIdTieBreaker() {
    var jobs = new ArrayList<Job>();
    for (int id = 9; id > 0; id--)
      jobs.add(
          j(
              id,
              Set.of("Java"),
              "Bachelor's Degree",
              1,
              "Software Developer",
              "IT / Software",
              "Bangkok"));
    var ranked =
        service.recommend(
            p("Bachelor's Degree", Set.of("Java"), 1, "Software Developer", "Bangkok"), jobs);
    assertEquals(List.of(1L, 2L, 3L, 4L, 5L), ranked.stream().map(m -> m.job().id()).toList());
    assertTrue(ranked.stream().allMatch(m -> m.score() == 100));
  }

  @Test
  void betterScorePrecedesLowerId() {
    var ranked =
        service.recommend(
            p("Bachelor's Degree", Set.of("Java"), 1, "Software Developer", "Bangkok"),
            List.of(
                j(
                    1,
                    Set.of("SQL"),
                    "Bachelor's Degree",
                    1,
                    "Software Developer",
                    "IT / Software",
                    "Bangkok"),
                j(
                    2,
                    Set.of("Java"),
                    "Bachelor's Degree",
                    1,
                    "Software Developer",
                    "IT / Software",
                    "Bangkok")));
    assertEquals(2, ranked.getFirst().job().id());
  }

  @Test
  void missingOrInvalidProfileCannotRecommend() {
    assertThrows(
        IllegalArgumentException.class, () -> service.recommend(null, List.of(developer())));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            service.recommend(
                p("Bachelor's Degree", Set.of(), 1, "Software Developer", "Bangkok"),
                List.of(developer())));
  }

  @Test
  void handlesSmallOrEmptyCatalogueAndLabels() {
    var p = p("Bachelor's Degree", Set.of("Java"), 1, "Software Developer", "Bangkok");
    assertTrue(service.recommend(p, List.of()).isEmpty());
    assertEquals(1, service.recommend(p, List.of(developer())).size());
    assertEquals("Strong Match", MatchingService.label(80));
    assertEquals("Good Match", MatchingService.label(60));
    assertEquals("Partial Match", MatchingService.label(40));
    assertEquals("Limited Match", MatchingService.label(0));
  }
}
