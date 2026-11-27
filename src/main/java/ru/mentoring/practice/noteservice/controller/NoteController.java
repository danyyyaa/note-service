package ru.mentoring.practice.noteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    private final NoteMapper noteMapper;

    @GetMapping("/{id}")
    public NoteResponse getNote(@PathVariable UUID id) {
        return noteMapper.toResponse(noteService.getNote(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse createNote(@RequestBody @Valid NoteRequest note) {
        return noteMapper.toResponse(noteService.createNote(note));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable UUID id) {
        noteService.deleteNote(id);
    }

    @PutMapping("/{id}")
    public NoteResponse updateNote(@PathVariable UUID id, @RequestBody NoteRequest request) {
        return noteMapper.toResponse(
                noteService.updateNote(id, request));
    }
}
