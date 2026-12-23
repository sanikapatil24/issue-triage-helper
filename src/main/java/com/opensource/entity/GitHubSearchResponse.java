package com.opensource.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown=true)
public record GitHubSearchResponse(List<GitHubIssueItem> items) {

}
