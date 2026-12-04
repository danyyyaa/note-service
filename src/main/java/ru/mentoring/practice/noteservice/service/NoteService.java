package ru.mentoring.practice.noteservice.service;

import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.List;
import java.util.UUID;

public interface NoteService {

    NoteEntity findById(UUID id);

    NoteEntity save(NoteRequest note);

    void deleteById(UUID id);

    NoteEntity updateNote(UUID id, NoteRequest note);

    List<NoteEntity> importNotes(List<NoteRequest> requests);

    List<NoteEntity> findAll();
}
