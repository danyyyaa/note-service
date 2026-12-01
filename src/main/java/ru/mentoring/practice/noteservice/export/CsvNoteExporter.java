package ru.mentoring.practice.noteservice.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.dto.NoteResponse;

import java.util.List;

@Component("csv")
@RequiredArgsConstructor
public class CsvNoteExporter implements NoteExporter {

    private final CsvMapper csvMapper;

    @Override
    public byte[] export(List<NoteResponse> notes) {
        try {
            CsvSchema schema = csvMapper.schemaFor(NoteResponse.class).withHeader();
            return csvMapper.writer(schema).writeValueAsBytes(notes);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("CSV export failed", e);
        }
    }
}