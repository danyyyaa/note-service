package ru.mentoring.practice.noteservice.repository;

import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository {

    Optional<NoteEntity> findById(UUID id);

    NoteEntity save(NoteEntity note);

    void deleteById(UUID id);

    NoteEntity updateNote(NoteEntity note);

    List<NoteEntity> findAll();

    long count();
}
