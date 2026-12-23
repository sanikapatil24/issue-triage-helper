package com.opensource.entity;

public class GitHubIssue {
	
	private String title;
	private String htmlUrl;
	private int comments;
	private String difficulty;
	
	public GitHubIssue(String title, String htmlUrl, int comments, String difficulty)
	{
		this.title=title;
		this.htmlUrl=htmlUrl;
		this.comments=comments;
		this.difficulty=difficulty;
	}
	
	public String getTitle()
	{
		return title;
	}
	
	public String getHtmlUrl()
	{
		return htmlUrl;
	}
	
	public int getComments()
	{
		return comments;
	}
	
	public String getDifficulty()
	{		
		return difficulty;
	}
	
}
