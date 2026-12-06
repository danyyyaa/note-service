package ru.mentoring.practice.noteservice.dto;

import java.util.UUID;

public record NoteResponse(

        UUID id,

        String text,

        String title,

        String author

) {
}
