package ru.mentoring.practice.noteservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.enums.NoteEventStatus;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;
import ru.mentoring.practice.noteservice.repository.NoteRepository;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class NoteKafkaMongoIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static final KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("apache/kafka:3.8.0"));

    @Container
    static final MongoDBContainer mongo = new MongoDBContainer("mongo:8.0");

    @DynamicPropertySource
    static void configureProperties(
            DynamicPropertyRegistry registry
    ) {
        // PostgreSQL
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        // Kafka
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);

        // MongoDB
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    private String token;

    @BeforeEach
    void cleanDatabase() throws Exception {
        noteRepository.deleteAll();
        mongoTemplate.remove(
                new Query(),
                NoteEventDocument.class
        );
        token = obtainToken();
    }

    @Test
    void shouldCreateNoteAndSaveEventToMongo() throws Exception {
        // 1. Создаём заметку
        String response = mockMvc.perform(
                        post("/notes")
                                .contentType(MediaType.APPLICATION_JSON)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .content("""
                                        {
                                            "title": "Integration test",
                                            "text": "Testing Kafka and MongoDB"
                                        }
                                        """)
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // 2. Получаем ID заметки
        JsonNode json = objectMapper.readTree(response);

        UUID noteId = UUID.fromString(json.get("id").asText());

        // 3. Проверяем PostgreSQL
        NoteEntity note = noteRepository.findById(noteId)
                .orElseThrow();

        assertEquals("Integration test", note.getTitle());
        assertEquals("Testing Kafka and MongoDB", note.getText());
        assertEquals("danil", note.getAuthor());

        // 4. Ждём обработки Kafka Consumer
        await()
                .atMost(20, TimeUnit.SECONDS)
                .pollInterval(200, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {

                    NoteEventDocument document =
                            mongoTemplate.findOne(
                                    org.springframework.data.mongodb.core.query.Query
                                            .query(
                                                    org.springframework.data.mongodb.core.query.Criteria
                                                            .where("noteId")
                                                            .is(noteId)
                                            ),
                                    NoteEventDocument.class
                            );

                    assertNotNull(document);

                    assertNotNull(document.getEventId());
                    assertEquals(noteId, document.getNoteId());
                    assertEquals("CREATED", document.getType());
                    assertEquals("danil", document.getAuthor());
                    assertEquals(
                            NoteEventStatus.NEW,
                            document.getStatus()
                    );
                    assertNotNull(document.getOccurredAt());
                });
    }

    private String obtainToken() throws Exception {
        String response = mockMvc.perform(
                        post("/auth/token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "username": "danil",
                                            "password": "password1"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).get("token").asText();
    }
}