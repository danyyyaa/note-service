package ru.mentoring.practice.noteservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
@AutoConfigureRestTestClient
class NoteControllerIntegrationTest {

    private static final String NOTE_ID =
            "11111111-1111-1111-1111-111111111111";

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    // POST /notes

    @Test
    @Sql("/sql/cleanup.sql")
    void shouldCreateNote() {
        String request = """
                {
                    "title": "Test title",
                    "text": "Test text",
                    "author": "Danil"
                }
                """;

        restTestClient.post()
                .uri("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .jsonPath("$.id").exists()
                .jsonPath("$.title").isEqualTo("Test title")
                .jsonPath("$.text").isEqualTo("Test text")
                .jsonPath("$.author").isEqualTo("Danil");
    }

    // GET /notes/{id}

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldGetNote() {
        restTestClient.get()
                .uri("/notes/{id}", NOTE_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(NOTE_ID)
                .jsonPath("$.title").isEqualTo("Test title")
                .jsonPath("$.text").isEqualTo("Test text")
                .jsonPath("$.author").isEqualTo("Danil");
    }

    // POST /notes/import

    @Test
    @Sql("/sql/cleanup.sql")
    void shouldImportNotes() {
        String request = """
                [
                    {
                        "title": "First note",
                        "text": "First text",
                        "author": "Danil"
                    },
                    {
                        "title": "Second note",
                        "text": "Second text",
                        "author": "Danil"
                    }
                ]
                """;

        restTestClient.post()
                .uri("/notes/import")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].title").isEqualTo("First note")
                .jsonPath("$[1].id").exists()
                .jsonPath("$[1].title").isEqualTo("Second note");
    }

    // DELETE /notes/{id}

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldDeleteNote() {
        restTestClient.delete()
                .uri("/notes/{id}", NOTE_ID)
                .exchange()
                .expectStatus().isNoContent();

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes WHERE id = ?",
                Integer.class,
                UUID.fromString(NOTE_ID)
        );

        assertEquals(0, count);
    }

    // PUT /notes/{id}

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldUpdateNote() {
        String request = """
                {
                    "title": "Updated title",
                    "text": "Updated text"
                }
                """;

        restTestClient.put()
                .uri("/notes/{id}", NOTE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(NOTE_ID)
                .jsonPath("$.title").isEqualTo("Updated title")
                .jsonPath("$.text").isEqualTo("Updated text")
                .jsonPath("$.author").isEqualTo("Danil");
    }

    // GET /notes/stats

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldGetStatsByAuthor() {
        restTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/notes/stats")
                        .queryParam("author", "Danil")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalNotes").isEqualTo(1)
                .jsonPath("$.lastNoteDate").exists();
    }
}
