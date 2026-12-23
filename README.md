# Open-Source Issue Triage Helper

A Spring Boot service that helps beginners find open-source issues they can actually solve.
It pulls "good first issue" tickets from GitHub, scores each one as **Easy / Medium / Hard**,
stores them in a database, and matches them to a user's languages and experience level.

## The problem

GitHub has hundreds of thousands of "good first issues", but they are not equal.
A beginner cannot tell which one is a 20-minute docs fix and which one needs a deep
understanding of the codebase, so many give up before their first contribution.

## Features

- Fetches issues from the GitHub Search API (with optional token for higher rate limits)
- Rule-based difficulty scoring from description length, comment count and maintainer labels
- Stores issues in a database and skips duplicates
- Background job that refreshes issues for configured languages every night
- Matching endpoint: filter by languages and experience level, least-discussed issues first
- Keyword search over issue titles
- Unit tests for the scoring logic

## How it works

```
GitHub API --> GitHubService --> DifficultyService --> IssueStorageService --> Database
                                                              ^
Scheduler (nightly) -----------------------------------------+
                                                              |
Browser / client --> IssueController --> /match, /search, /saved
```

## Tech stack

- Java 17, Spring Boot, Spring Web (`RestClient`), Spring Data JPA
- H2 (file database for local development)
- JUnit 5 and AssertJ
- Maven

## Getting started

Prerequisites: Java 17+ and Maven.

```bash
git clone <your-repo-url>
cd <project-folder>

# Optional but recommended: a read-only GitHub token raises the search limit from 10 to 30 requests/minute
export GITHUB_TOKEN=your_token_here

./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## API

| Endpoint | Description |
|---|---|
| `GET /sync?language=java&limit=10` | Fetch issues from GitHub, score them and save new ones |
| `GET /saved` | List all saved issues |
| `GET /match?languages=java,python&level=beginner` | Matching issues; `level` is `beginner`, `intermediate` or `advanced` |
| `GET /search?keyword=docs` | Search saved issues by title keyword |
| `GET /triage?language=java&limit=10` | Live fetch with difficulty, nothing saved |

Example:

```
GET /match?languages=java&level=beginner
```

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

## How difficulty is scored

| Signal | Score |
|---|---|
| Description 2000+ characters | +2 |
| Description 600+ characters | +1 |
| 5+ comments | +2 |
| 2-4 comments | +1 |
| Label like `easy`, `beginner`, `size/s` | -1 |

Score 0-1 = **Easy**, 2 = **Medium**, 3+ = **Hard**.
This is a simple heuristic that I tuned against real GitHub data.

## Tests

```bash
./mvnw test
```

## Future work

- Search issue descriptions, not just titles
- Match on frameworks and topics, not only language
- PostgreSQL instead of H2
- A simple web frontend
- Docker image and deployment
- `POST` for `/sync`, plus pagination on `/saved`

## What I learned

Layered Spring Boot design (controller, service, repository), consuming a REST API with
JSON mapping, JPA and derived queries, scheduled jobs, handling API rate limits and secrets,
and unit testing.