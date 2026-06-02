# GitHubRepoApp

Spring Boot application that lists non-fork GitHub repositories for a given user.

The application uses the public GitHub REST API. Unauthenticated requests may be subject to GitHub rate limits.

## Requirements

- Java 25
- Gradle Wrapper

## Run

```bash
./gradlew bootRun
```

If it won't work on port 8080, you can use e.g.:
```bash
./gradlew bootRun --args='--server.port=8081'
```

Application will start on:

http://localhost:8080

## Endpoint

```http
GET /api/github/{username}/repos
```

Example:

```http
GET /api/github/egi-megi/repos
```

## Tests

```bash
./gradlew test
```

Integration tests use WireMock.