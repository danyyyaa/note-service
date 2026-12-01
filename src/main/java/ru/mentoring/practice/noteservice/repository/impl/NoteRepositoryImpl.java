package ru.mentoring.practice.noteservice.repository.impl;

import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.repository.NoteRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NoteRepositoryImpl implements NoteRepository {

    private final Map<UUID, NoteEntity> notesMap = new ConcurrentHashMap<>();

    @Override
    public Optional<NoteEntity> findById(UUID id) {
        return Optional.ofNullable(notesMap.get(id));
    }

    @Override
    public NoteEntity save(NoteEntity note) {
        note.setId(UUID.randomUUID());
        notesMap.put(note.getId(), note);
        return note;
    }

    @Override
    public void deleteById(UUID id) {
        notesMap.remove(id);
    }

    @Override
    public NoteEntity updateNote(NoteEntity note) {
        notesMap.put(note.getId(), note);
        return notesMap.get(note.getId());
    }

    @Override
    public List<NoteEntity> findAll() {
        return List.copyOf(notesMap.values());
    }

    @Override
    public long count() {
        return notesMap.size();
    }
}
