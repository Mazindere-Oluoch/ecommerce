package com.nderitu.ecommerce.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "storage")
public record StorageProperties(String endpoint,
                                String region,
                                String bucket,
                                String accessKey,
                                String secretKey,
                                Duration uploadUrlTtl,
                                Duration readUrlTtl) {
}
