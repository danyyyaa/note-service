package ru.mentoring.practice.noteservice.messaging.consumer;

import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;
import ru.mentoring.practice.noteservice.repository.ClickHouseEventRepository;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClickHouseNoteEventConsumer {

    private final ClickHouseEventRepository repository;
    private final Tracer tracer;

    @KafkaListener(
            topics = "note-events",
            groupId = "note-event-clickhouse-consumer"
    )
    public void consume(NoteEvent event) {

        String traceId = tracer.currentSpan() != null
                ? tracer.currentSpan().context().traceId()
                : null;

        repository.save(event, traceId);

        log.info("Event saved to ClickHouse: eventId={}", event.eventId());
    }
}