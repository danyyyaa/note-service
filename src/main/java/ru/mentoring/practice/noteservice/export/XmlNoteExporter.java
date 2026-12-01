package ru.mentoring.practice.noteservice.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.dto.NoteResponse;

import java.util.List;

@Component("xml")
@RequiredArgsConstructor
public class XmlNoteExporter implements NoteExporter {

    private final XmlMapper xmlMapper;

    @Override
    public byte[] export(List<NoteResponse> notes) {
        try {
            return xmlMapper.writeValueAsBytes(notes);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("XML export failed", e);
        }
    }

}