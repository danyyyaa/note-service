package ru.mentoring.practice.noteservice.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;

import java.sql.Timestamp;

@Repository
public class ClickHouseEventRepository {

    @Qualifier("clickHouseJdbcTemplate")
    private final JdbcTemplate jdbcTemplate;

    public ClickHouseEventRepository(@Qualifier("clickHouseJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(NoteEvent event, String traceId) {
        jdbcTemplate.update("""
                        INSERT INTO note_events
                        (event_id, type, note_id, author, occurred_at, trace_id)
                        VALUES (?, ?, ?, ?, ?, ?)
                        """,
                event.eventId(),
                event.type().name(),
                event.noteId(),
                event.author(),
                Timestamp.from(event.occurredAt()),
                traceId == null ? "" : traceId
        );
    }
}