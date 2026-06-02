package com.githubrepoapp;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class GitHubService {

    private final GitHubClient gitHubClient;

    GitHubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    List<RepositoryResponse> getRepositories(
            String username) {

        return gitHubClient.getRepositories(username)
                .stream()
                .filter(repository -> !repository.fork())
                .map(repository -> {

                    List<BranchResponse> branches =
                            gitHubClient.getBranches(
                                            repository.owner().login(),
                                            repository.name())
                                    .stream()
                                    .map(branch ->
                                            new BranchResponse(
                                                    branch.name(),
                                                    branch.commit().sha()))
                                    .toList();

                    return new RepositoryResponse(
                            repository.name(),
                            repository.owner().login(),
                            branches);
                })
                .toList();
    }
}
