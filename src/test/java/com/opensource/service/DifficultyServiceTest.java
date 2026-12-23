package com.opensource.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.opensource.entity.GitHubIssueItem;
import com.opensource.entity.Label;

class DifficultyServiceTest {

    private final DifficultyService service = new DifficultyService();

    // Helper: test issue banvnyacha shortcut
    private GitHubIssueItem issue(String body, int comments, String... labelNames) {
        List<Label> labels = new ArrayList<>();
        for (String name : labelNames) {
            labels.add(new Label(name));
        }
        return new GitHubIssueItem("Test issue", "https://example.com/1", comments, body, labels);
    }

    @Test
    void shortIssueWithNoCommentsIsEasy() {
        GitHubIssueItem item = issue("x".repeat(400), 0);

        String result = service.calculate(item);

        assertThat(result).isEqualTo("Easy");
    }

    @Test
    void longBodyAndManyCommentsIsHard() {
        GitHubIssueItem item = issue("x".repeat(2500), 5);   // +2 +2 = 4

        assertThat(service.calculate(item)).isEqualTo("Hard");
    }

    @Test
    void mediumBodyAndFewCommentsIsMedium() {
        GitHubIssueItem item = issue("x".repeat(700), 2);    // +1 +1 = 2

        assertThat(service.calculate(item)).isEqualTo("Medium");
    }

    @Test
    void easyLabelLowersTheScore() {
        GitHubIssueItem item = issue("x".repeat(2500), 0, "difficulty: easy");  // +2 -1 = 1

        assertThat(service.calculate(item)).isEqualTo("Easy");
    }

    @Test
    void onlyOneEasyLabelIsCounted() {
        // +2 (body) +1 (comments) -1 (labels, ekdach) = 2 -> Medium
        GitHubIssueItem item = issue("x".repeat(2500), 2, "beginner", "size/s");

        assertThat(service.calculate(item)).isEqualTo("Medium");
    }

    @Test
    void nullBodyDoesNotCrash() {
        GitHubIssueItem item = issue(null, 0);

        assertThat(service.calculate(item)).isEqualTo("Easy");
    }

    @Test
    void issueDFromOurExercise() {
        // Tumhi hand ne kela hota: body 700, comments 3, labels bug + beginner = 1 -> Easy
        GitHubIssueItem item = issue("x".repeat(700), 3, "bug", "beginner");

        assertThat(service.calculate(item)).isEqualTo("Easy");
    }
}
