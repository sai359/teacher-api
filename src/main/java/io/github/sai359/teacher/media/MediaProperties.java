package io.github.sai359.teacher.media;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("teacher.media")
public record MediaProperties(String bucket, Duration uploadUrlTtl, Duration viewUrlTtl,
                              long maxImageBytes, long maxVideoBytes) {}
