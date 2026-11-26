package ru.mentoring.practice.noteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes")
public class NoteController {

    private final NoteService noteService;

    @GetMapping("/{id}")
    public Object getNote(@PathVariable UUID id) {
        return noteService.getNote(id);
    }

    @PostMapping
    public Object createNote(@RequestBody NoteEntity note) {
        return noteService.createNote(note);
    }

    @DeleteMapping("/{id}")
    public void deleteNote(@PathVariable UUID id) {
        noteService.deleteNote(id);
    }
}
