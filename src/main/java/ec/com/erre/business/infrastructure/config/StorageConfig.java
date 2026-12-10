package ec.com.erre.business.infrastructure.config;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * The S3 client of the object storage (SeaweedFS, ADR 0034). The endpoint and the keys of the
 * service come from the environment (OpenBao, through External Secrets). Path-style addresses
 * ({@code endpoint/bucket/key}), because SeaweedFS has no DNS per bucket.
 */
@Configuration
class StorageConfig {

    @Bean(destroyMethod = "close")
    S3Client s3Client(
            @Value("${erre.storage.endpoint}") URI endpoint,
            @Value("${erre.storage.region}") String region,
            @Value("${erre.storage.access-key}") String accessKey,
            @Value("${erre.storage.secret-key}") String secretKey) {
        return S3Client.builder()
                .endpointOverride(endpoint)
                .region(Region.of(region))
                .forcePathStyle(true)
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey)))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();
    }
}
