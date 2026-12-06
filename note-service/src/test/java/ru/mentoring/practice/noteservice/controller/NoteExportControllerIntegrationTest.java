package ru.mentoring.practice.noteservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@AutoConfigureRestTestClient
class NoteExportControllerIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldExportNotesAsJson() {
        restTestClient.get()
                .uri("/notes/export?format=JSON")
                .exchange()
                .expectStatus().isOk()
                .expectBody(byte[].class)
                .value(bytes -> {
                    String response =
                            new String(bytes, StandardCharsets.UTF_8);

                    assertTrue(response.contains("Test title"));
                    assertTrue(response.contains("Test text"));
                    assertTrue(response.contains("Danil"));
                });
    }
}
