package ru.mentoring.practice.noteservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.entity.NoteEntity;

@Mapper(componentModel = "spring")
public interface NoteMapper {

    NoteResponse toResponse(NoteEntity noteEntity);

    NoteEntity toEntity(NoteRequest noteRequest);

    void updateEntity(NoteRequest request, @MappingTarget NoteEntity entity);


}
