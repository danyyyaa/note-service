package ru.mentoring.practice.noteservice.service;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.enums.ExportType;
import ru.mentoring.practice.noteservice.export.NoteExporter;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.service.impl.NoteExportServiceImpl;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteExportServiceImplTest {

    @Mock
    private NoteService noteService;

    @Mock
    private NoteMapper noteMapper;

    @Mock
    private NoteExporter jsonExporter;

    @Mock
    private NoteExporter csvExporter;

    @Mock
    private NoteExporter xmlExporter;

    private NoteExportServiceImpl noteExportService;

    private final List<NoteEntity> entities = List.of(
            new NoteEntity(),
            new NoteEntity()
    );

    private final List<NoteResponse> responses = List.of(
            new NoteResponse(UUID.randomUUID(), "First note", "title", "author"),
            new NoteResponse(UUID.randomUUID(), "Second note", "title", "author")
    );

    @BeforeEach
    void setUp() {
        Map<String, NoteExporter> exporters = Map.of(
                "json", jsonExporter,
                "csv", csvExporter,
                "xml", xmlExporter
        );

        noteExportService = new NoteExportServiceImpl(
                exporters,
                noteService,
                noteMapper
        );
    }

    @ParameterizedTest
    @CsvSource({
            "JSON, json",
            "CSV, csv",
            "XML, xml"
    })
    void exportNotes_ShouldReturnExportedBytes(
            ExportType format,
            String beanName
    ) {
        // Arrange
        byte[] expected = "exported data".getBytes(StandardCharsets.UTF_8);

        NoteExporter exporter = switch (format) {
            case JSON -> jsonExporter;
            case CSV -> csvExporter;
            case XML -> xmlExporter;
        };

        when(noteService.findAll()).thenReturn(entities);
        when(noteMapper.toResponse(entities)).thenReturn(responses);
        when(exporter.export(responses)).thenReturn(expected);

        // Act
        byte[] actual = noteExportService.exportNotes(format);

        // Assert
        assertThat(actual).isEqualTo(expected);

        verify(noteService).findAll();
        verify(noteMapper).toResponse(entities);
        verify(exporter).export(responses);
    }
}
