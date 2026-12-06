package ru.mentoring.practice.noteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mentoring.practice.noteservice.dto.NoteRevisionResponse;
import ru.mentoring.practice.noteservice.service.NoteService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes/history")
public class HistoryController {

    private final NoteService noteService;

    @GetMapping
    public Page<NoteRevisionResponse> getRevisionHistory(
            @PageableDefault(size = 10, sort = "changedAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return noteService.getRevisionHistory(pageable);
    }
}
