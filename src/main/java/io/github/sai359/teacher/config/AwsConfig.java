package io.github.sai359.teacher.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/**
 * AWS clients. Credentials come from the default chain (an IAM role on AWS, your profile locally):
 * never from code or config files.
 */
@Configuration
public class AwsConfig {

    @Bean
    S3Client s3Client(AwsProperties props) {
        return S3Client.builder().region(Region.of(props.region())).build();
    }

    @Bean
    S3Presigner s3Presigner(AwsProperties props) {
        return S3Presigner.builder().region(Region.of(props.region())).build();
    }

    @Bean
    @ConditionalOnProperty(name = "teacher.crypto.provider", havingValue = "kms", matchIfMissing = true)
    KmsClient kmsClient(AwsProperties props) {
        return KmsClient.builder().region(Region.of(props.region())).build();
    }

    @ConfigurationProperties("teacher.aws")
    public record AwsProperties(String region) {}
}
