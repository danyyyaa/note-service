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

@SpringBootTest
@Testcontainers
@AutoConfigureRestTestClient
class HistoryControllerIntegrationTest {

    private static final String NOTE_ID =
            "11111111-1111-1111-1111-111111111111";

    @Autowired
    private RestTestClient restTestClient;

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Test
    @Sql({
            "/sql/cleanup.sql",
            "/sql/insert-note.sql",
            "/sql/insert-note-revision.sql"
    })
    void shouldGetRevisionHistory() {
        restTestClient.get()
                .uri("/notes/history?page=0&size=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(1)
                .jsonPath("$.content[0].id")
                .isEqualTo("22222222-2222-2222-2222-222222222222")
                .jsonPath("$.content[0].noteId").isEqualTo(NOTE_ID)
                .jsonPath("$.content[0].oldTitle").isEqualTo("Old title")
                .jsonPath("$.content[0].oldText").isEqualTo("Old text")
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.size").isEqualTo(10);
    }
}
