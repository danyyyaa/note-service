package ru.mentoring.practice.noteservice.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "note-service.notes")
public record NoteProperties(int maxCount) {
}