package com.opensource.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown=true)
public record GitHubIssueItem
		(String title,
		@JsonProperty("html_url") String htmlUrl,
		int comments,
		String body,
		List<Label>labels) 
		{}
