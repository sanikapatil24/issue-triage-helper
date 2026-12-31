package com.opensource.scheduler;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.opensource.service.IssueStorageService;

@Component
public class IssueSyncScheduler {

    private final List<String> LANGUAGES;
    private final IssueStorageService storageService;
    
    

    public IssueSyncScheduler(IssueStorageService storageService,@Value("${app.languages}") List<String> languages) {
        this.storageService = storageService;
        this.LANGUAGES=languages;
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void syncAll() {

        for (String language : LANGUAGES) {
            try {
            	int count = storageService.sync(language, 30, true);
            } catch (Exception e) {
            }
        }
    }
}
