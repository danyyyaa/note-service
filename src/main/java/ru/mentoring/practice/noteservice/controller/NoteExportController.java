package ru.mentoring.practice.noteservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mentoring.practice.noteservice.enums.ExportType;
import ru.mentoring.practice.noteservice.service.NoteExportService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notes/export")
public class NoteExportController {

    private final NoteExportService noteExportService;

    @GetMapping()
    public byte[] exportNotes(@RequestParam(defaultValue = "JSON") ExportType format) {
        return noteExportService.exportNotes(format);
    }
}
