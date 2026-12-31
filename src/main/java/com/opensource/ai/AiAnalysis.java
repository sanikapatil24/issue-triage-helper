package com.opensource.ai;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiAnalysis(String difficulty, List<String> skills, String summary) {

}
