package com.opensourceradar.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Enables {@code @Scheduled} ingestion jobs defined in the {@code scheduler} package. */
@Configuration
@EnableScheduling
public class SchedulingConfig {}
