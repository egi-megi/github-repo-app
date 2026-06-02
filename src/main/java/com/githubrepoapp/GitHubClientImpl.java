package com.githubrepoapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

@Component
class GitHubClientImpl implements GitHubClient {

    private final RestClient restClient;

    GitHubClientImpl(
            RestClient.Builder builder,
            @Value("${github.api.url}") String githubApiUrl) {

        this.restClient = builder
                .baseUrl(githubApiUrl)
                .build();
    }

    @Override
    public List<GitHubRepositoryDTO> getRepositories(
            String username) {

        try {

            GitHubRepositoryDTO[] response =
                    restClient.get()
                            .uri("/users/{username}/repos", username)
                            .retrieve()
                            .body(GitHubRepositoryDTO[].class);

            return Arrays.asList(response);

        } catch (HttpClientErrorException.NotFound e) {
            throw new UserNotFoundException(username);
        } catch (HttpClientErrorException.Forbidden e) {
        throw new GitHubRateLimitExceededException();
        }

    }

    @Override
    public List<GitHubBranchDTO> getBranches(
            String owner,
            String repositoryName) {


        try {

            GitHubBranchDTO[] response =
                    restClient.get()
                            .uri("/repos/{owner}/{repo}/branches",
                                    owner,
                                    repositoryName)
                            .retrieve()
                            .body(GitHubBranchDTO[].class);

            return Arrays.asList(response);

        } catch (HttpClientErrorException.Forbidden e) {

            throw new GitHubRateLimitExceededException();
        }
    }

}
