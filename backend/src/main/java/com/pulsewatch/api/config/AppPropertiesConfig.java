package com.pulsewatch.api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({MonitoringProperties.class, RateLimitProperties.class, AiProperties.class})
public class AppPropertiesConfig {
}
