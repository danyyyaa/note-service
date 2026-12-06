package ru.mentoring.practice.noteservice.export;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component("json")
@RequiredArgsConstructor
public class JsonNoteExporter implements NoteExporter {

    private final ObjectMapper objectMapper;

    @Override
    public byte[] export(List<NoteResponse> notes) {
        return objectMapper.writeValueAsBytes(notes);
    }
}