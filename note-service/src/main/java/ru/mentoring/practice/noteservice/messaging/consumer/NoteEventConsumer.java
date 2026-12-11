package ru.mentoring.practice.noteservice.messaging.consumer;

import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.enums.NoteEventStatus;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;
import ru.mentoring.practice.noteservice.repository.NoteEventRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoteEventConsumer {

    private final NoteEventRepository repository;
    private final Tracer tracer;

    @KafkaListener(
            topics = "note-events",
            groupId = "note-event-mongodb-consumer"
    )
    public void consume(NoteEvent event) {
        log.info("Received event: {}", event);

        String traceId = tracer.currentSpan() != null
                ? tracer.currentSpan().context().traceId()
                : null;

        NoteEventDocument document = NoteEventDocument.builder()
                .id(event.eventId())
                .eventId(event.eventId())
                .type(event.type().name())
                .noteId(event.noteId())
                .author(event.author())
                .occurredAt(event.occurredAt())
                .status(NoteEventStatus.NEW)
                .traceId(traceId)
                .build();

        try {
            repository.insert(document);

            log.info("Event saved to MongoDB: eventId={}", event.eventId());

        } catch (DuplicateKeyException exception) {
            log.info("Duplicate event ignored: eventId={}", event.eventId());
        }
    }
}