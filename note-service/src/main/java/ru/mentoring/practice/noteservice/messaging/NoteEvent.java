package ru.mentoring.practice.noteservice.messaging;

import ru.mentoring.practice.noteservice.enums.NoteEventType;

import java.time.Instant;
import java.util.UUID;

public record NoteEvent(
        UUID eventId,
        NoteEventType type,
        UUID noteId,
        String author,
        Instant occurredAt
) {}