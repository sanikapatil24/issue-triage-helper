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
    private String difficulty;
    private String language;

    public SavedIssue() {}  
    
    public SavedIssue(String title, String htmlUrl, int comments, String difficulty, String language) {
        this.title = title;
        this.htmlUrl = htmlUrl;
        this.comments = comments;
        this.difficulty = difficulty;
        this.language = language;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getHtmlUrl() { return htmlUrl; }
    public int getComments() { return comments; }
    public String getDifficulty() { return difficulty; }
    public String getLanguage() { return language; }
}