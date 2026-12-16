package io.github.sai359.teacher.crypto;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("teacher.crypto")
public record CryptoProperties(String provider, String kmsKeyId, String localMasterKey, Duration keyCacheTtl) {}
