package com.githubrepoapp;

record GitHubRepositoryDTO(
        String name,
        boolean fork,
        GitHubOwnerDTO owner
) {}