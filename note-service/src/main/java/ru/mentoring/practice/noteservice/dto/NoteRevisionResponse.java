package ru.mentoring.practice.noteservice.dto;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record NoteRevisionResponse(
        UUID id,
        UUID noteId,
        String oldTitle,
        String oldText,
        LocalDateTime changedAt
) {
}