package ru.mentoring.practice.noteservice.repository;

import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.Optional;
import java.util.UUID;

public interface NoteRepository {

    Optional<NoteEntity> getNote(UUID id);

    NoteEntity createNote(NoteEntity note);

    void deleteNote(UUID id);

    NoteEntity updateNote(NoteEntity note);

    long count();
}
