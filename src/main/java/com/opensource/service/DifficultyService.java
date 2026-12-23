package com.opensource.service;

import org.springframework.stereotype.Service;

import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.Label;

@Service
public class DifficultyService {

    public String calculate(GitHubIssueItem item) {
    	
    	System.out.println("3. DifficultyService: " + item.title());
    	
        int score = 0;

        // 1. Body length 
        int bodyLength = (item.body() == null) ? 0 : item.body().length();
        if (bodyLength >= 2000) {
            score += 2;
        } else if (bodyLength >= 600) {
            score += 1;
        }

        // 2. Comments
        if (item.comments() >= 5) {
            score += 2;
        } else if (item.comments() >= 2) {
            score += 1;
        }

        // 3. Labels
        if (item.labels() != null) {
            for (Label label : item.labels()) {
                String name = label.name().toLowerCase();
                if (name.contains("easy") || name.equals("beginner") || name.equals("size/s")) {
                    score -= 1;
                    break; 
                }
            }
        }

        // Score → difficulty
        if (score <= 1) {
            return "Easy";
        } else if (score == 2) {
            return "Medium";
        } else {
            return "Hard";
        }
    }
}
