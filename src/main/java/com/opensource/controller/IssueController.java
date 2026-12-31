package com.opensource.controller;

import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.opensource.ai.AiAnalysis;
import com.opensource.ai.AiIssueAnalyzer;
import com.opensource.entity.GitHubIssue;
import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.Label;
import com.opensource.entity.MatchedIssue;
import com.opensource.entity.SavedIssue;
import com.opensource.service.DifficultyService;
import com.opensource.service.GitHubService;
import com.opensource.service.IssueStorageService;

@RestController
public class IssueController {
	
	private final GitHubService gitHubService;
	private final DifficultyService difficultyService;
	private final IssueStorageService storageService;
	private final AiIssueAnalyzer aiAnalyzer;

	public IssueController(GitHubService gitHubService,
	                       DifficultyService difficultyService,
	                       IssueStorageService storageService,
	                       AiIssueAnalyzer aiAnalyzer) {
	    this.gitHubService = gitHubService;
	    this.difficultyService = difficultyService;
	    this.storageService = storageService;
	    this.aiAnalyzer = aiAnalyzer;
	}
	
	@GetMapping("/match-skills")
	public List<MatchedIssue> matchSkills(@RequestParam List<String> skills,
	                                      @RequestParam(defaultValue = "beginner") String level) {
	    return storageService.matchBySkills(skills, level);
	}
	
	@GetMapping("/sync-ai")
	public String syncWithAi(@RequestParam(defaultValue = "java") String language,
	                         @RequestParam(defaultValue = "3") int limit) {
	    int safeLimit = Math.min(limit, 5);   // AI slow aahe, mhanun max 5
	    int count = storageService.sync(language, safeLimit, true);
	    return count + " navin issues save zale (AI sahit)";
	}

	
	@GetMapping("/triage")
	public List<GitHubIssue> triage(@RequestParam(defaultValue = "java") String language, @RequestParam(defaultValue = "10") int limit) {
		
	    List<GitHubIssue> result = new ArrayList<>();
	    
	    int safeLimit = Math.min(limit, 100);

	    for (GitHubIssueItem item : gitHubService.fetchGoodFirstIssues(language,safeLimit)) {
	        String difficulty = difficultyService.calculate(item);
	        result.add(new GitHubIssue(item.title(), item.htmlUrl(), item.comments(), difficulty));
	    }

	    return result;
	}
	
	@GetMapping("/sync")
	public String sync(@RequestParam(defaultValue = "java") String language,
	                   @RequestParam(defaultValue = "10") int limit) {
	    int count = storageService.sync(language, limit);
	    return count + " navin issues save zale";
	}

	@GetMapping("/saved")
	public List<SavedIssue> saved() {
	    return storageService.getAll();
	}
	
	@GetMapping("/match")
	public List<SavedIssue> match(@RequestParam List<String> languages,
	                              @RequestParam(defaultValue = "beginner") String level) {
	    return storageService.match(languages, level);
	}
	
	@GetMapping("/search")
	public List<SavedIssue> search(@RequestParam String keyword) {
	    return storageService.search(keyword);
	}
	
	@GetMapping("/rate-limit")
	public String rateLimit() {
	    return gitHubService.getRateLimit();
	}

}