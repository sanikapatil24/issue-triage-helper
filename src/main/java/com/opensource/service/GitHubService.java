package com.opensource.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.GitHubSearchResponse;

@Service
public class GitHubService {

    private final RestClient restClient;

    public GitHubService(@Value("${github.token:}") String token) {

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json");

        if (!token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        } else {
        }

        this.restClient = builder.build();
    }
    
    public String getRateLimit() {
        return restClient.get().uri("/rate_limit").retrieve().body(String.class);
    }

    public List<GitHubIssueItem> fetchGoodFirstIssues(String language,int limit) {
    	
    	
        String query = "label:\"good first issue\" language:" + language + " state:open is:issue";

        GitHubSearchResponse response = restClient.get()
                .uri("/search/issues?q={q}&per_page={n}", query, limit)
                .retrieve()
                .body(GitHubSearchResponse.class);

        return response.items();
    }
}