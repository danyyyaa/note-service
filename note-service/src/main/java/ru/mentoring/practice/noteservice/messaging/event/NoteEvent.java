package ru.mentoring.practice.noteservice.messaging.event;

import lombok.Builder;
import ru.mentoring.practice.noteservice.enums.NoteEventType;

import java.time.Instant;
import java.util.UUID;

@Builder
public record NoteEvent(
        UUID eventId,
        NoteEventType type,
        UUID noteId,
        String author,
        Instant occurredAt
) {}