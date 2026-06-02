package com.githubrepoapp;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GitHubIntegrationTest {


    @Autowired
    private TestRestTemplate restTemplate;
    static WireMockServer wireMockServer;

    @BeforeAll
    static void beforeAll() {
        wireMockServer = new WireMockServer(9999);
        wireMockServer.start();
    }

    @AfterAll
    static void afterAll() {
        wireMockServer.stop();
    }

    @Test
    void returnRepositories() {

        wireMockServer.stubFor(
                get(urlEqualTo("/users/gitHubUser/repos"))
                        .willReturn(
                                okJson("""
                                [
                                  {
                                    "name":"repo1",
                                    "fork":false,
                                    "owner":{
                                      "login":"gitHubUser"
                                    }
                                  }
                                ]
                                """)));

        wireMockServer.stubFor(
                get(urlEqualTo("/repos/gitHubUser/repo1/branches"))
                        .willReturn(
                                okJson("""
                                [
                                  {
                                    "name":"main",
                                    "commit":{
                                      "sha":"abc123"
                                    }
                                  }
                                ]
                                """)));

        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        "/api/github/gitHubUser/repos",
                        String.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
                .contains("repo1");

        assertThat(response.getBody())
                .contains("gitHubUser");

        assertThat(response.getBody())
                .contains("abc123");

        assertThat(response.getBody())
                .doesNotContain("repo2");
    }

    @Test
    void exceptionUserDoesNotExist() {

        wireMockServer.stubFor(
                get(urlEqualTo("/users/noGitHubUser/repos"))
                        .willReturn(
                                aResponse()
                                        .withStatus(404)));

        ResponseEntity<ErrorResponse> response =
                restTemplate.getForEntity(
                        "/api/github/noGitHubUser/repos",
                        ErrorResponse.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(response.getBody().status())
                .isEqualTo(404);

        assertThat(response.getBody().message())
                .isEqualTo("GitHub user 'noGitHubUser' not found");
    }

    void userHasNoPublicRepository() {

        wireMockServer.stubFor(
                get(urlEqualTo("/users/gitHubUser/repos"))
                        .willReturn(
                                okJson("[]")));

        ResponseEntity<RepositoryResponse[]> response =
                restTemplate.getForEntity(
                        "/api/github/gitHubUser/repositories",
                        RepositoryResponse[].class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
                .isEmpty();

    }

    void userHasOnlyForksRepositories() {

        wireMockServer.stubFor(
                get(urlEqualTo("/users/gitHubUser/repos"))
                        .willReturn(
                                okJson("""
                        [
                          {
                            "name":"fork1",
                            "fork":true,
                            "owner":{
                              "login":"gitHubUser"
                            }
                          }
                        ]
                        """)));

        ResponseEntity<RepositoryResponse[]> response =
                restTemplate.getForEntity(
                        "/api/github/gitHubUser/repositories",
                        RepositoryResponse[].class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(response.getBody())
                .isEmpty();
    }
}