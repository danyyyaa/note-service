package ru.mentoring.practice.noteservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.exception.NoteLimitExceededException;
import ru.mentoring.practice.noteservice.exception.NoteNotFoundException;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.metrics.NoteMetrics;
import ru.mentoring.practice.noteservice.property.NoteProperties;
import ru.mentoring.practice.noteservice.repository.NoteRepository;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final NoteProperties noteProperties;
    private final NoteMetrics noteMetrics;

    @Override
    public NoteEntity getNote(UUID id) {
        return noteRepository.getNote(id).orElseThrow(() ->
                new NoteNotFoundException(String.format("note %s is not found", id)));
    }

    @Override
    public NoteEntity createNote(NoteRequest request) {
        validateNoteCount();

        NoteEntity entity = noteMapper.toEntity(request);
        noteMetrics.incrementCreated();

        return noteRepository.createNote(entity);
    }

    @Override
    public void deleteNote(UUID id) {
        noteRepository.getNote(id).orElseThrow(() ->
                new NoteNotFoundException(String.format("note %s is not found", id)));

        noteRepository.deleteNote(id);
    }

    @Override
    public NoteEntity updateNote(UUID id, NoteRequest request) {
        NoteEntity entity = getNote(id);

        noteMapper.updateEntity(request, entity);

        return noteRepository.updateNote(entity);
    }

    @Override
    public List<NoteEntity> findAll() {
        return noteRepository.findAll();
    }

    private void validateNoteCount() {
        int maxCount = noteProperties.maxCount();

        if (maxCount != -1 && noteRepository.count() >= maxCount) {
            throw new NoteLimitExceededException("Note limit exceeded");
        }
    }
}
