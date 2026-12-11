package ru.mentoring.practice.noteservice.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.mentoring.practice.noteservice.aspect.LogExecutionTime;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteRevisionResponse;
import ru.mentoring.practice.noteservice.dto.NoteStatsResponse;
import ru.mentoring.practice.noteservice.dto.NoteUpdateRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.entity.NoteRevisionEntity;
import ru.mentoring.practice.noteservice.enums.NoteEventType;
import ru.mentoring.practice.noteservice.exception.NoteLimitExceededException;
import ru.mentoring.practice.noteservice.exception.NoteNotFoundException;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.mapper.NoteRevisionMapper;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;
import ru.mentoring.practice.noteservice.messaging.producer.NoteEventProducer;
import ru.mentoring.practice.noteservice.metrics.NoteMetrics;
import ru.mentoring.practice.noteservice.property.NoteProperties;
import ru.mentoring.practice.noteservice.repository.NoteRepository;
import ru.mentoring.practice.noteservice.repository.NoteRevisionRepository;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@LogExecutionTime
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final NoteProperties noteProperties;
    private final NoteMetrics noteMetrics;
    private final NoteRevisionRepository noteRevisionRepository;
    private final NoteRevisionMapper noteRevisionMapper;
    private final CacheManager cacheManager;
    private final NoteEventProducer noteEventProducer;

    @Override
    public NoteEntity findById(UUID id) {
        return noteRepository.findById(id).orElseThrow(() ->
                new NoteNotFoundException(String.format("note %s is not found", id)));
    }

    @Override
    @CacheEvict(cacheNames = "authorStats", key = "#result.author")
    public synchronized NoteEntity save(NoteRequest request) {
        validateNoteCount();

        NoteEntity entity = noteMapper.toEntity(request);
        entity.setAuthor(getCurrentUsername());

        NoteEntity savedEntity = noteRepository.save(entity);

        noteMetrics.incrementCreated();

        NoteEvent noteEvent = NoteEvent.builder()
                .eventId(UUID.randomUUID())
                .type(NoteEventType.CREATED)
                .noteId(savedEntity.getId())
                .author(savedEntity.getAuthor())
                .occurredAt(Instant.now())
                .build();

        noteEventProducer.send(noteEvent);

        return savedEntity;
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "authorStats", allEntries = true)
    public List<NoteEntity> importNotes(List<NoteRequest> requests) {
        List<NoteEntity> entities = new ArrayList<>();

        int currentCount = (int) noteRepository.count();
        int maxCount = noteProperties.maxCount();

        String author = getCurrentUsername();

        for (NoteRequest request : requests) {
            if (maxCount != -1 && currentCount + entities.size() >= maxCount) {
                throw new NoteLimitExceededException("Note limit exceeded");
            }

            NoteEntity entity = noteMapper.toEntity(request);
            entity.setAuthor(author);

            entities.add(entity);
        }

        List<NoteEntity> saved = noteRepository.saveAll(entities);

        saved.forEach(note -> noteMetrics.incrementCreated());

        return saved;
    }

    @Override
    public void deleteById(UUID id) {
        NoteEntity note = noteRepository.findById(id).orElseThrow(() ->
                new NoteNotFoundException(String.format("note %s is not found", id)));

        checkOwnership(note);

        noteRepository.deleteById(id);

        cacheManager.getCache("authorStats").evict(note.getAuthor());

        NoteEvent noteEvent = NoteEvent.builder()
                .eventId(UUID.randomUUID())
                .type(NoteEventType.DELETED)
                .noteId(note.getId())
                .author(note.getAuthor())
                .occurredAt(Instant.now())
                .build();

        noteEventProducer.send(noteEvent);
    }

    @Override
    @Transactional
    public NoteEntity updateNote(UUID id, NoteUpdateRequest request) {
        NoteEntity entity = findById(id);

        checkOwnership(entity);

        NoteRevisionEntity revision =
                noteRevisionMapper.toEntity(entity);

        noteRevisionRepository.save(revision);

        noteMapper.updateEntity(request, entity);

        NoteEvent noteEvent = NoteEvent.builder()
                .eventId(UUID.randomUUID())
                .type(NoteEventType.UPDATED)
                .noteId(entity.getId())
                .author(entity.getAuthor())
                .occurredAt(Instant.now())
                .build();

        noteEventProducer.send(noteEvent);

        return entity;
    }

    @Override
    public List<NoteEntity> findAll() {
        return noteRepository.findAll();
    }

    @Override
    public Page<NoteRevisionResponse> getRevisionHistory(Pageable pageable) {
        return noteRevisionRepository.findAll(pageable)
                .map(noteRevisionMapper::toResponse);
    }

    @Override
    @Cacheable(cacheNames = "authorStats", key = "#author")
    public NoteStatsResponse getStatsByAuthor(String author) {
        return noteRepository.getStatsByAuthor(author);
    }

    private void validateNoteCount() {
        int maxCount = noteProperties.maxCount();

        if (maxCount != -1 && noteRepository.count() >= maxCount) {
            throw new NoteLimitExceededException("Note limit exceeded");
        }
    }

    private String getCurrentUsername() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return authentication.getName();
    }

    private void checkOwnership(NoteEntity note) {
        String currentUsername = getCurrentUsername();

        if (!note.getAuthor().equals(currentUsername)) {
            throw new AccessDeniedException("You are not the owner of this note");
        }
    }
}
