package ru.mentoring.practice.noteservice.service;

import ru.mentoring.practice.noteservice.enums.ExportType;

public interface NoteExportService {

    byte[] exportNotes(ExportType format);
}
