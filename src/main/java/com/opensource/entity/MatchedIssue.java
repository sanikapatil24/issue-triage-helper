package com.opensource.entity;
import java.util.List;

public record MatchedIssue(String title, String htmlUrl, String difficulty, String summary,
                           String language, int comments, List<String> matchedSkills, int score) {}
