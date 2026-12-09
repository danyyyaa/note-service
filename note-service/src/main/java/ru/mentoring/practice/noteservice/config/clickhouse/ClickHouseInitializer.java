package ru.mentoring.practice.noteservice.config.clickhouse;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClickHouseInitializer {

    @Qualifier("clickHouseJdbcTemplate")
    private final JdbcTemplate jdbcTemplate;

    public ClickHouseInitializer(@Qualifier("clickHouseJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS note_events
                (
                    event_id UUID,
                    type LowCardinality(String),
                    note_id UUID,
                    author String,
                    occurred_at DateTime64(3, 'UTC'),
                    trace_id String
                )
                ENGINE = MergeTree()
                ORDER BY (note_id, occurred_at, event_id)
                """);
    }
}