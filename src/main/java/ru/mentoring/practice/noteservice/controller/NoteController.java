package ru.mentoring.practice.noteservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.dto.NoteStatsResponse;
import ru.mentoring.practice.noteservice.dto.NoteUpdateRequest;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    private final NoteMapper noteMapper;

    @GetMapping("/{id}")
    public NoteResponse getNote(@PathVariable UUID id) {
        return noteMapper.toResponse(noteService.findById(id));
    }

    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@RequestBody @Valid NoteRequest note) {
        NoteResponse response = noteMapper.toResponse(noteService.save(note));

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public List<NoteResponse> importNotes(@RequestBody List<@Valid NoteRequest> requests) {

        return noteService.importNotes(requests)
                .stream()
                .map(noteMapper::toResponse)
                .toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable UUID id) {
        noteService.deleteById(id);
    }

    @PutMapping("/{id}")
    public NoteResponse updateNote(@PathVariable UUID id, @RequestBody @Valid NoteUpdateRequest request) {
        return noteMapper.toResponse(
                noteService.updateNote(id, request));
    }

    @GetMapping("/stats")
    public NoteStatsResponse getStatsByAuthor(@RequestParam String author) {
        return noteService.getStatsByAuthor(author);
    }
}
