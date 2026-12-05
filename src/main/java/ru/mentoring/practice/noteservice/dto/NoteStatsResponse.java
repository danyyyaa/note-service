package ru.mentoring.practice.noteservice.dto;

import java.time.LocalDateTime;

public record NoteStatsResponse(
        long totalNotes,
        LocalDateTime lastNoteDate
) {
}