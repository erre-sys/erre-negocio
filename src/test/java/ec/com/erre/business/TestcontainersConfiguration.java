package ec.com.erre.business;

import java.time.Duration;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * Real PostgreSQL and a real SeaweedFS (the same S3 as in the cluster, ADR 0034) for the tests and
 * for running the service locally ({@code ./mvnw spring-boot:test-run}).
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    static final String BUCKET = "erre-test-negocio";
    private static final int S3_PORT = 8333;

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:18.1"));
    }

    /** Without S3 users configured, SeaweedFS accepts any key: the tests use made-up ones. */
    @Bean
    GenericContainer<?> seaweedfsContainer() {
        return new GenericContainer<>(DockerImageName.parse("chrislusf/seaweedfs:4.57"))
                .withCommand("server", "-dir=/data", "-s3", "-master.volumeSizeLimitMB=64")
                .withExposedPorts(S3_PORT)
                .waitingFor(
                        Wait.forHttp("/")
                                .forPort(S3_PORT)
                                .forStatusCodeMatching(status -> status < 500)
                                .withStartupTimeout(Duration.ofMinutes(2)));
    }

    @Bean
    DynamicPropertyRegistrar storageProperties(GenericContainer<?> seaweedfsContainer) {
        return registry -> {
            registry.add(
                    "erre.storage.endpoint",
                    () ->
                            "http://"
                                    + seaweedfsContainer.getHost()
                                    + ":"
                                    + seaweedfsContainer.getMappedPort(S3_PORT));
            registry.add("erre.storage.bucket", () -> BUCKET);
            registry.add("erre.storage.access-key", () -> "test");
            registry.add("erre.storage.secret-key", () -> "test-secret");
        };
    }

    /** In the cluster the chart creates the bucket; here, the tests. */
    @Bean
    InitializingBean createBucket(S3Client s3) {
        return () -> {
            if (s3.listBuckets().buckets().stream().noneMatch(b -> b.name().equals(BUCKET))) {
                s3.createBucket(create -> create.bucket(BUCKET));
            }
        };
    }
}
