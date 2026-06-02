package com.githubrepoapp;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)

class GitHubRateLimitExceededException extends RuntimeException {

    GitHubRateLimitExceededException() {
        super("GitHub API rate limit exceeded. Please try again later");
    }
}
