package ru.mentoring.practice.noteservice.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteUpdateRequest(

        @NotBlank
        String text,

        @NotBlank
        String title
) {
}
