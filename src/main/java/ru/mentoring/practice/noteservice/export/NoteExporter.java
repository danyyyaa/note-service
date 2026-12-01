package ru.mentoring.practice.noteservice.export;

import ru.mentoring.practice.noteservice.dto.NoteResponse;

import java.util.List;

public interface NoteExporter {
    byte[] export(List<NoteResponse> notes);
}