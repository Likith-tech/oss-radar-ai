package com.opensourceradar.backend.github.config;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

@Configuration
@EnableConfigurationProperties(GithubProperties.class)
@RequiredArgsConstructor
public class GithubClientConfig {

  private static final String GITHUB_API_VERSION = "2022-11-28";

  /**
   * WebClient's default in-memory buffer limit (256KB) is too small for GitHub's paginated
   * responses — a single page of 100 issues, each with full body text and labels, routinely exceeds
   * it and fails with DataBufferLimitException. 10MB comfortably covers a full page of any of the
   * list endpoints this client calls.
   */
  private static final int MAX_IN_MEMORY_SIZE_BYTES = 10 * 1024 * 1024;

  private final GithubProperties properties;

  @Bean
  public WebClient githubRestWebClient() {
    return baseBuilder().baseUrl(properties.getBaseUrl()).build();
  }

  @Bean
  public WebClient githubGraphQlWebClient() {
    return baseBuilder().baseUrl(properties.getGraphqlUrl()).build();
  }

  private WebClient.Builder baseBuilder() {
    HttpClient httpClient =
        HttpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, properties.getConnectTimeoutMillis())
            .responseTimeout(Duration.ofMillis(properties.getReadTimeoutMillis()));

    ExchangeStrategies exchangeStrategies =
        ExchangeStrategies.builder()
            .codecs(
                configurer -> configurer.defaultCodecs().maxInMemorySize(MAX_IN_MEMORY_SIZE_BYTES))
            .build();

    WebClient.Builder builder =
        WebClient.builder()
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .exchangeStrategies(exchangeStrategies)
            .defaultHeader(HttpHeaders.USER_AGENT, properties.getUserAgent())
            .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
            .defaultHeader("X-GitHub-Api-Version", GITHUB_API_VERSION)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

    if (properties.getToken() != null && !properties.getToken().isBlank()) {
      builder.filter(authHeaderFilter(properties.getToken()));
    }

    return builder;
  }

  private ExchangeFilterFunction authHeaderFilter(String token) {
    return ExchangeFilterFunction.ofRequestProcessor(
        request ->
            Mono.just(
                ClientRequest.from(request)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build()));
  }
}
