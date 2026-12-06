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
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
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

    @Autowired
    private ObjectMapper objectMapper;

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

        byte[] response = restTestClient.post()
                .uri("/notes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().exists("Location")
                .expectBody()
                .returnResult()
                .getResponseBody();

        NoteResponse note = objectMapper.readValue(response, NoteResponse.class);

        Map<String, Object> dbNote = jdbcTemplate.queryForMap(
                "SELECT * FROM notes WHERE id = ?",
                UUID.fromString(String.valueOf(note.id()))
        );

        assertEquals("Test title", dbNote.get("title"));
        assertEquals("Test text", dbNote.get("text"));
        assertEquals("Danil", dbNote.get("author"));
    }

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
                .jsonPath("$.length()").isEqualTo(2);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes",
                Integer.class
        );

        assertEquals(2, count);

        Integer danilNotes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes WHERE author = ?",
                Integer.class,
                "Danil"
        );

        assertEquals(2, danilNotes);

        Integer firstNote = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes WHERE title = ? AND text = ?",
                Integer.class,
                "First note",
                "First text"
        );

        assertEquals(1, firstNote);
    }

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
                .jsonPath("$.title").isEqualTo("Updated title")
                .jsonPath("$.text").isEqualTo("Updated text");

        Map<String, Object> dbNote = jdbcTemplate.queryForMap(
                "SELECT * FROM notes WHERE id = ?",
                UUID.fromString(NOTE_ID)
        );

        assertEquals("Updated title", dbNote.get("title"));
        assertEquals("Updated text", dbNote.get("text"));
        assertEquals("Danil", dbNote.get("author"));

        Integer revisionsCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM note_revisions WHERE note_id = ?",
                Integer.class,
                UUID.fromString(NOTE_ID)
        );

        assertEquals(1, revisionsCount);

        Map<String, Object> revision = jdbcTemplate.queryForMap(
                "SELECT * FROM note_revisions WHERE note_id = ?",
                UUID.fromString(NOTE_ID)
        );

        assertEquals("Test title", revision.get("old_title"));
        assertEquals("Test text", revision.get("old_text"));

        Integer version = jdbcTemplate.queryForObject(
                "SELECT version FROM notes WHERE id = ?",
                Integer.class,
                UUID.fromString(NOTE_ID)
        );

        assertEquals(1, version);
    }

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
