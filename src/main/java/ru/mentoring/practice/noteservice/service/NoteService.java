package ru.mentoring.practice.noteservice.service;

import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.UUID;

public interface NoteService {

    NoteEntity getNote(UUID id);

    NoteEntity createNote(NoteEntity note);

    void deleteNote(UUID id);

    NoteEntity updateNote(NoteEntity note);
}
