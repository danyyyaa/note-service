package ru.mentoring.practice.noteservice;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.clickhouse.ClickHouseContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    protected static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    protected static final MongoDBContainer mongo = new MongoDBContainer("mongo:8.0");

    protected static final KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("apache/kafka:3.8.0"));

    protected static final ClickHouseContainer clickHouse =
            new ClickHouseContainer("clickhouse/clickhouse-server:24.8")
                    .withDatabaseName("notes")
                    .withUsername("default")
                    .withPassword("test");

    static {
        postgres.start();
        mongo.start();
        kafka.start();
        clickHouse.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // PostgreSQL
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        // MongoDB
        registry.add("spring.mongodb.uri", mongo::getReplicaSetUrl);

        // Kafka
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);

        // ClickHouse
        registry.add("app.clickhouse.datasource.url", clickHouse::getJdbcUrl);
        registry.add("app.clickhouse.datasource.username", clickHouse::getUsername);
        registry.add("app.clickhouse.datasource.password", clickHouse::getPassword);
        registry.add("app.clickhouse.datasource.driver-class-name", () -> "com.clickhouse.jdbc.ClickHouseDriver");
    }
}