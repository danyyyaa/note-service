package ru.mentoring.practice.noteservice.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.mentoring.practice.noteservice.AbstractIntegrationTest;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NoteControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String NOTE_ID =
            "11111111-1111-1111-1111-111111111111";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    @Qualifier("postgresJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = obtainToken();
    }

    @Test
    @Sql("/sql/cleanup.sql")
    void shouldCreateNote() throws Exception {

        String request = """
                {
                    "title": "Test title",
                    "text": "Test text"
                }
                """;

        MvcResult result = mockMvc.perform(post("/notes")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();

        NoteResponse note = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                NoteResponse.class
        );

        Map<String, Object> dbNote = jdbcTemplate.queryForMap(
                "SELECT * FROM notes WHERE id = ?",
                UUID.fromString(String.valueOf(note.id()))
        );

        assertEquals("Test title", dbNote.get("title"));
        assertEquals("Test text", dbNote.get("text"));
        assertEquals("danil", dbNote.get("author"));
    }

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldGetNote() throws Exception {

        mockMvc.perform(get("/notes/{id}", NOTE_ID)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(NOTE_ID))
                .andExpect(jsonPath("$.title").value("Test title"))
                .andExpect(jsonPath("$.text").value("Test text"))
                .andExpect(jsonPath("$.author").value("danil"));
    }

    @Test
    @Sql("/sql/cleanup.sql")
    void shouldImportNotes() throws Exception {

        String request = """
                [
                    {
                        "title": "First note",
                        "text": "First text"
                    },
                    {
                        "title": "Second note",
                        "text": "Second text"
                    }
                ]
                """;

        mockMvc.perform(post("/notes/import")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2));

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes",
                Integer.class
        );

        assertEquals(2, count);

        Integer danilNotes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes WHERE author = ?",
                Integer.class,
                "danil"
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
    void shouldDeleteNote() throws Exception {

        mockMvc.perform(delete("/notes/{id}", NOTE_ID)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM notes WHERE id = ?",
                Integer.class,
                UUID.fromString(NOTE_ID)
        );

        assertEquals(0, count);
    }

    @Test
    @Sql({"/sql/cleanup.sql", "/sql/insert-note.sql"})
    void shouldUpdateNote() throws Exception {

        String request = """
                {
                    "title": "Updated title",
                    "text": "Updated text"
                }
                """;

        mockMvc.perform(put("/notes/{id}", NOTE_ID)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.text").value("Updated text"));

        Map<String, Object> dbNote = jdbcTemplate.queryForMap(
                "SELECT * FROM notes WHERE id = ?",
                UUID.fromString(NOTE_ID)
        );

        assertEquals("Updated title", dbNote.get("title"));
        assertEquals("Updated text", dbNote.get("text"));
        assertEquals("danil", dbNote.get("author"));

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
    void shouldGetStatsByAuthor() throws Exception {

        mockMvc.perform(get("/notes/stats")
                        .header("Authorization", "Bearer " + token)
                        .param("author", "danil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalNotes").value(1))
                .andExpect(jsonPath("$.lastNoteDate").exists());
    }

    private String obtainToken() throws Exception {

        String request = """
                {
                    "username": "danil",
                    "password": "password1"
                }
                """;

        MvcResult result = mockMvc.perform(post("/auth/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();

        return objectMapper.readTree(response)
                .get("token")
                .asText();
    }
}
