package ru.mentoring.practice.noteservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.enums.ExportType;
import ru.mentoring.practice.noteservice.export.NoteExporter;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.service.NoteExportService;
import ru.mentoring.practice.noteservice.service.NoteService;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NoteExportServiceImpl implements NoteExportService {

    private final Map<String, NoteExporter> exporters;
    private final NoteService noteService;
    private final NoteMapper noteMapper;

    @Override
    public byte[] exportNotes(ExportType format) {
        NoteExporter exporter = exporters.get(format.name().toLowerCase());

        List<NoteResponse> notesResponse = noteMapper.toResponse(noteService.findAll());
        return exporter.export(notesResponse);
    }
}
