package com.opensourceradar.backend.config;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@Getter
@Setter
@ConfigurationProperties(prefix = "app.cors")
public class CorsProperties {

    @NotEmpty
    private List<String> allowedOrigins;

    @NotEmpty
    private List<String> allowedMethods;

    @NotEmpty
    private List<String> allowedHeaders;

    private boolean allowCredentials;
}
