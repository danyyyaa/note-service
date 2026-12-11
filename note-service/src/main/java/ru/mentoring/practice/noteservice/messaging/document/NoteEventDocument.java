package ru.mentoring.practice.noteservice.messaging.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import ru.mentoring.practice.noteservice.enums.NoteEventStatus;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "note_event_log")
public class NoteEventDocument {

    @Id
    private UUID id;

    @Indexed(unique = true)
    private UUID eventId;

    private String type;

    private UUID noteId;

    private String author;

    private Instant occurredAt;

    private NoteEventStatus status;

    private String traceId;
}