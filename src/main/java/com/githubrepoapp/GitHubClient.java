package com.githubrepoapp;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;

interface GitHubClient {

    List<GitHubRepositoryDTO> getRepositories(String username);

    List<GitHubBranchDTO> getBranches(
            String owner,
            String repositoryName);
}

