package ru.mentoring.practice.noteservice.entity;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class NoteEntity {

    private UUID id;

    private String text;
}
