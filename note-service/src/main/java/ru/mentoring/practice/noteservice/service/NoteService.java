package ru.mentoring.practice.noteservice.service;

import org.springframework.data.domain.Page;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteRevisionResponse;
import ru.mentoring.practice.noteservice.dto.NoteStatsResponse;
import ru.mentoring.practice.noteservice.dto.NoteUpdateRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

public interface NoteService {

    NoteEntity findById(UUID id);

    NoteEntity save(NoteRequest note);

    void deleteById(UUID id);

    NoteEntity updateNote(UUID id, NoteUpdateRequest note);

    List<NoteEntity> importNotes(List<NoteRequest> requests);

    List<NoteEntity> findAll();

    Page<NoteRevisionResponse> getRevisionHistory(Pageable pageable);

    NoteStatsResponse getStatsByAuthor(String author);
}
