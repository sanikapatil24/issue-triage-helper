# Open-Source Issue Triage Helper

A Java Spring Boot application that helps beginners find open-source GitHub issues based on their skills and experience.

The application fetches beginner-friendly issues from GitHub, evaluates their difficulty, stores them in a database, and recommends suitable issues to developers.

## Problem Statement

Finding the right issue for a first open-source contribution can be challenging.

GitHub has thousands of open issues, but not all of them are suitable for beginners. Some require only a small documentation change, while others need a good understanding of the codebase.

Beginners may find it difficult to identify which issues match their current skills.

This application helps solve that problem by analyzing issues and recommending tasks based on programming languages and experience levels.

## Features

- Fetches open issues from GitHub using the GitHub Search API.
- Analyzes issue difficulty and classifies issues as Easy, Medium, or Hard.
- Uses issue descriptions, comment counts, and maintainer labels for difficulty scoring.
- Stores issues in a database and avoids duplicate records.
- Automatically refreshes issues for configured languages every night.
- Recommends issues based on programming languages and experience levels.
- Prioritizes issues with fewer comments.
- Supports keyword-based searches on issue titles.
- Includes unit tests for difficulty scoring.

## How It Works

```text
                    GitHub API
                         |
                         v
                    GitHubService
                         |
                         v
                  DifficultyService
                         |
                         v
                IssueStorageService
                         |
                         v
                     Database
                         ^
                         |
                  Nightly Scheduler


                 Browser / Client
                         |
                         v
                   IssueController
                         |
             +-----------+-----------+
             |           |           |
           /match      /search     /saved
```

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend development |
| Spring Boot | Application framework |
| Spring Web (RestClient) | External API integration |
| Spring Data JPA | Database operations |
| H2 Database | Local data storage |
| Maven | Dependency management |
| JUnit 5 | Unit testing |
| AssertJ | Test assertions |

## Getting Started

### Prerequisites

Make sure you have the following installed:

- Java 17 or later
- Maven
- Git

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd <project-folder>
```

### 2. Configure GitHub Token (Optional)

A GitHub personal access token helps increase the GitHub API request limit.

Set the environment variable:

```bash
export GITHUB_TOKEN=your_token_here
```

For Windows PowerShell:

```powershell
$env:GITHUB_TOKEN="your_token_here"
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

For Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The application will start at:

`http://localhost:8080`

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/sync?language=java&limit=10` | Fetch, analyze, and save new GitHub issues |
| GET | `/saved` | Retrieve all saved issues |
| GET | `/match?languages=java,python&level=beginner` | Find issues based on skills and experience |
| GET | `/search?keyword=docs` | Search saved issues by title |
| GET | `/triage?language=java&limit=10` | Fetch and analyze issues without saving them |

### Example Request

Find beginner-friendly Java issues:

```http
GET /match?languages=java&level=beginner
```

### Example Response

```json
[
  {
    "id": 1,
    "title": "Fix typo in README",
    "htmlUrl": "https://github.com/example/repo/issues/42",
    "comments": 0,
    "difficulty": "Easy",
    "language": "java"
  }
]
```

## Difficulty Scoring

The application uses a rule-based approach to estimate issue difficulty.

| Condition | Score |
|---|---:|
| Description has 2,000 or more characters | +2 |
| Description has 600 or more characters | +1 |
| Issue has 5 or more comments | +2 |
| Issue has 2–4 comments | +1 |
| Contains labels such as `easy`, `beginner`, or `size/s` | -1 |

### Difficulty Classification

| Total Score | Difficulty |
|---|---|
| 0–1 | Easy |
| 2 | Medium |
| 3 or more | Hard |

These scores provide a simple estimate of the effort required to solve an issue. They are not a guarantee of actual difficulty.

## Running Tests

To execute the unit tests:

```bash
./mvnw test
```

## Future Improvements

- Add search support for issue descriptions.
- Support frameworks and technologies in issue matching.
- Migrate from H2 to PostgreSQL.
- Develop a simple web frontend.
- Add Docker support and deployment.
- Introduce pagination for saved issues.
- Change the `/sync` endpoint from GET to POST.

## Learning Outcomes

This project provides practical experience with:

- Java and Spring Boot application development.
- Layered architecture using controllers, services, and repositories.
- Integrating external REST APIs.
- Mapping JSON responses to Java objects.
- Database operations using Spring Data JPA.
- Writing custom database queries.
- Scheduling background jobs.
- Managing API rate limits and environment variables.
- Writing and running unit tests.