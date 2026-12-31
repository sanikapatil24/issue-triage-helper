package com.opensource.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class SavedIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 500)
    private String title;

    @Column(unique = true, length = 500)
    private String htmlUrl;

    private int comments;

    private String difficulty;       // vaparla jato: AI asel tar AI cha, nahi tar rule-based cha
    private String ruleDifficulty;   // rule-based cha (Evaluation sathi)
    private String aiDifficulty;     // AI cha (null = AI chalala nahi)

    @Column(length = 500)
    private String skills;           // "java,oauth2,saml"

    @Column(length = 1000)
    private String summary;

    private String language;

    public SavedIssue() {}

    public SavedIssue(String title, String htmlUrl, int comments, String difficulty,
                      String ruleDifficulty, String aiDifficulty,
                      String skills, String summary, String language) {
        this.title = title;
        this.htmlUrl = htmlUrl;
        this.comments = comments;
        this.difficulty = difficulty;
        this.ruleDifficulty = ruleDifficulty;
        this.aiDifficulty = aiDifficulty;
        this.skills = skills;
        this.summary = summary;
        this.language = language;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getHtmlUrl() { return htmlUrl; }
    public int getComments() { return comments; }
    public String getDifficulty() { return difficulty; }
    public String getRuleDifficulty() { return ruleDifficulty; }
    public String getAiDifficulty() { return aiDifficulty; }
    public String getSkills() { return skills; }
    public String getSummary() { return summary; }
    public String getLanguage() { return language; }
}