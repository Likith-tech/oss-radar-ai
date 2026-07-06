package com.opensourceradar.backend.github.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.opensourceradar.backend.github.config.GithubProperties;
import com.opensourceradar.backend.github.exception.GithubNotFoundException;
import com.opensourceradar.backend.github.exception.GithubRateLimitExceededException;
import java.io.IOException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

class GithubRestClientTest {

  private MockWebServer server;
  private GithubRestClient client;

  @BeforeEach
  void setUp() throws IOException {
    server = new MockWebServer();
    server.start();
    WebClient webClient = WebClient.builder().baseUrl(server.url("/").toString()).build();
    client = new GithubRestClient(webClient, new GithubProperties());
  }

  @AfterEach
  void tearDown() throws IOException {
    server.shutdown();
  }

  @Test
  void getRepository_parsesRepoFields() {
    server.enqueue(
        new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody(
                """
                        {"id":123,"name":"radar","full_name":"acme/radar","stargazers_count":10,"forks_count":2}
                        """));

    StepVerifier.create(client.getRepository("acme", "radar"))
        .assertNext(
            dto -> {
              assertThat(dto.id()).isEqualTo(123L);
              assertThat(dto.fullName()).isEqualTo("acme/radar");
              assertThat(dto.stargazersCount()).isEqualTo(10);
              assertThat(dto.forksCount()).isEqualTo(2);
            })
        .verifyComplete();
  }

  @Test
  void getRepository_404_mapsToGithubNotFoundException() {
    server.enqueue(new MockResponse().setResponseCode(404));

    StepVerifier.create(client.getRepository("acme", "missing"))
        .expectError(GithubNotFoundException.class)
        .verify();
  }

  @Test
  void getRepository_rateLimitExhausted_mapsToRateLimitException() {
    server.enqueue(
        new MockResponse()
            .setResponseCode(403)
            .addHeader("X-RateLimit-Remaining", "0")
            .addHeader("X-RateLimit-Reset", "1700000000"));

    StepVerifier.create(client.getRepository("acme", "radar"))
        .expectErrorSatisfies(
            error -> {
              assertThat(error).isInstanceOf(GithubRateLimitExceededException.class);
              assertThat(((GithubRateLimitExceededException) error).getResetEpochSeconds())
                  .isEqualTo(1700000000L);
            })
        .verify();
  }

  @Test
  void listAllIssues_followsLinkHeaderPagination() {
    server.enqueue(
        new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .addHeader(
                "Link", "<" + server.url("/repos/acme/radar/issues?page=2") + ">; rel=\"next\"")
            .setBody("[{\"id\":1,\"number\":1,\"title\":\"first\",\"state\":\"open\"}]"));
    server.enqueue(
        new MockResponse()
            .setResponseCode(200)
            .addHeader("Content-Type", "application/json")
            .setBody("[{\"id\":2,\"number\":2,\"title\":\"second\",\"state\":\"open\"}]"));

    StepVerifier.create(client.listAllIssues("acme", "radar").collectList())
        .assertNext(issues -> assertThat(issues).hasSize(2))
        .verifyComplete();
  }
}
