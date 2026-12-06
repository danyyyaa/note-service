package ru.mentoring.practice.noteservice.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteRequest(

        @NotBlank
        String text,

        @NotBlank
        String title,

        @NotBlank
        String author

) {
}
