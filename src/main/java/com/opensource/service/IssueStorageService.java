package com.opensource.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.opensource.ai.AiAnalysis;
import com.opensource.ai.AiIssueAnalyzer;
import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.MatchedIssue;
import com.opensource.entity.SavedIssue;
import com.opensource.repository.SavedIssueRepository;

@Service
public class IssueStorageService {

    private final GitHubService gitHubService;
    private final DifficultyService difficultyService;
    private final SavedIssueRepository repository;
    private final AiIssueAnalyzer aiAnalyzer;

    public IssueStorageService(GitHubService gitHubService,
                               DifficultyService difficultyService,
                               SavedIssueRepository repository,
                               AiIssueAnalyzer aiAnalyzer) {
        this.gitHubService = gitHubService;
        this.difficultyService = difficultyService;
        this.repository = repository;
        this.aiAnalyzer = aiAnalyzer;
    }

    // ---------- Search ----------

    public List<SavedIssue> search(String keyword) {
        return repository.findByTitleContainingIgnoreCase(keyword);
    }

    // ---------- Sync ----------

    // AI nahi, fast (browser /sync sathi)
    public int sync(String language, int limit) {
        return sync(language, limit, false);
    }

    public int sync(String language, int limit, boolean useAi) {
        int savedCount = 0;

        for (GitHubIssueItem item : gitHubService.fetchGoodFirstIssues(language, limit)) {

            if (repository.existsByHtmlUrl(item.htmlUrl())) {
                continue;
            }

            String ruleDifficulty = difficultyService.calculate(item);

            String difficulty = ruleDifficulty;
            String aiDifficulty = null;
            String skills = "";
            String summary = "";

            if (useAi) {
                AiAnalysis ai = analyzeSafely(item);
                if (ai != null) {
                    aiDifficulty = ai.difficulty();
                    difficulty = aiDifficulty;
                    skills = ai.skills().isEmpty() ? "" : "," + String.join(",", ai.skills()) + ",";
                    summary = ai.summary();
                }
            }

            repository.save(new SavedIssue(item.title(), item.htmlUrl(), item.comments(),
                    difficulty, ruleDifficulty, aiDifficulty, skills, summary, language));
            savedCount++;
        }

        return savedCount;
    }

    // AI fail zala (Ollama band, timeout, chuk answer) tari app chalu rahto
    private AiAnalysis analyzeSafely(GitHubIssueItem item) {
        try {
            return aiAnalyzer.analyze(item);
        } catch (Exception e) {
            System.out.println("AI fail zala, rule-based vaparto: " + e.getMessage());
            return null;
        }
    }

    // ---------- Matching ----------

    // Level (beginner/intermediate/advanced) -> konti difficulty chalel
    private List<String> difficultiesFor(String level) {
        if (level.equalsIgnoreCase("beginner")) {
            return List.of("Easy");
        } else if (level.equalsIgnoreCase("intermediate")) {
            return List.of("Easy", "Medium");
        }
        return List.of("Easy", "Medium", "Hard");
    }

    // Language ne match (/match)
    public List<SavedIssue> match(List<String> languages, String level) {

        List<String> cleaned = new ArrayList<>();
        for (String lang : languages) {
            cleaned.add(lang.trim().toLowerCase());
        }

        return repository.findByLanguageInAndDifficultyInOrderByCommentsAsc(
                cleaned, difficultiesFor(level));
    }

    // Skills ne match (/match-skills)
    public List<MatchedIssue> matchBySkills(List<String> userSkills, String level) {

        // 1. User che skills saaf kara
        List<String> skills = new ArrayList<>();
        for (String s : userSkills) {
            if (s != null && !s.isBlank()) {
                skills.add(s.trim().toLowerCase());
            }
        }

        // 2. Level nusar issues ghya, pratyek la score dya
        List<MatchedIssue> result = new ArrayList<>();
        for (SavedIssue issue : repository.findByDifficultyIn(difficultiesFor(level))) {

            String issueSkills = (issue.getSkills() == null) ? "" : issue.getSkills();
            List<String> matched = new ArrayList<>();

            for (String skill : skills) {
                boolean inSkills = issueSkills.contains("," + skill + ",");
                boolean isLanguage = skill.equals(issue.getLanguage());
                if (inSkills || isLanguage) {
                    matched.add(skill);
                }
            }

            if (!matched.isEmpty()) {
                result.add(new MatchedIssue(issue.getTitle(), issue.getHtmlUrl(), issue.getDifficulty(),
                        issue.getSummary(), issue.getLanguage(), issue.getComments(),
                        matched, matched.size()));
            }
        }

        // 3. Jast skills match zalele aadhi; barobari asel tar kami comments aadhi
        result.sort((a, b) -> {
            if (a.score() != b.score()) {
                return Integer.compare(b.score(), a.score());
            }
            return Integer.compare(a.comments(), b.comments());
        });

        return result;
    }

    // ---------- Saved ----------

    public List<SavedIssue> getAll() {
        return repository.findAll();
    }
}