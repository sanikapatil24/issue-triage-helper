package com.opensource.service;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.SavedIssue;
import com.opensource.repository.SavedIssueRepository;

@Service
public class IssueStorageService {

    private final GitHubService gitHubService;
    private final DifficultyService difficultyService;
    private final SavedIssueRepository repository;

    public IssueStorageService(GitHubService gitHubService,
                               DifficultyService difficultyService,
                               SavedIssueRepository repository) {
        this.gitHubService = gitHubService;
        this.difficultyService = difficultyService;
        this.repository = repository;
    }
    
    public List<SavedIssue> search(String keyword) {
        return repository.findByTitleContainingIgnoreCase(keyword);
    }

    public int sync(String language, int limit) {
        int savedCount = 0;

        for (GitHubIssueItem item : gitHubService.fetchGoodFirstIssues(language, limit)) {

            if (repository.existsByHtmlUrl(item.htmlUrl())) {
                continue;
            }

            String difficulty = difficultyService.calculate(item);

            SavedIssue issue = new SavedIssue(
                    item.title(), item.htmlUrl(), item.comments(), difficulty, language);

            repository.save(issue);
            savedCount++;
        }

        return savedCount;
    }
    
    public List<SavedIssue> match(List<String> languages, String level) {

        List<String> cleaned = new ArrayList<>();
        for (String lang : languages) {
            cleaned.add(lang.trim().toLowerCase());
        }

        List<String> difficulties;
        if (level.equalsIgnoreCase("beginner")) {
            difficulties = List.of("Easy");
        } else if (level.equalsIgnoreCase("intermediate")) {
            difficulties = List.of("Easy", "Medium");
        } else {
            difficulties = List.of("Easy", "Medium", "Hard");
        }

        return repository.findByLanguageInAndDifficultyInOrderByCommentsAsc(cleaned, difficulties);
    }
    
    

    public List<SavedIssue> getAll() {
        return repository.findAll();
    }
}
