package com.opensource.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.opensource.entity.SavedIssue;

public interface SavedIssueRepository extends JpaRepository<SavedIssue, Long> {

    boolean existsByHtmlUrl(String htmlUrl);
    
    List<SavedIssue> findByLanguageInAndDifficultyInOrderByCommentsAsc(
            List<String> languages, List<String> difficulties);
    
    List<SavedIssue> findByTitleContainingIgnoreCase(String keyword);
    
    List<SavedIssue> findByDifficultyIn(List<String> difficulties);
}