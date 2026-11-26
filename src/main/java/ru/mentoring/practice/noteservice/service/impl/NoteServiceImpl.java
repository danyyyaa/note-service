package ru.mentoring.practice.noteservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.exceptionl.NoteNotFoundException;
import ru.mentoring.practice.noteservice.repository.NoteRepository;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;

    @Override
    public NoteEntity getNote(UUID id) {
        return noteRepository.getNote(id).orElseThrow(() ->
                new NoteNotFoundException(String.format("note %s not found", id)));
    }

    @Override
    public NoteEntity createNote(NoteEntity note) {
        return noteRepository.createNote(note);
    }

    @Override
    public void deleteNote(UUID id) {
        noteRepository.deleteNote(id);
    }

    @Override
    public NoteEntity updateNote(NoteEntity note) {
        NoteEntity entity = getNote(note.getId());

        return null;
    }
}
