package com.opensource.ai;

import com.opensource.entity.GitHubIssueItem;

public interface AiIssueAnalyzer {
    AiAnalysis analyze(GitHubIssueItem item);
}