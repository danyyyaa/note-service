package ru.mentoring.practice.noteservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.dto.NoteResponse;
import ru.mentoring.practice.noteservice.dto.NoteUpdateRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NoteMapper {

    NoteResponse toResponse(NoteEntity noteEntity);

    @Mapping(target = "author", ignore = true)
    NoteEntity toEntity(NoteRequest noteRequest);

    List<NoteResponse> toResponse(List<NoteEntity> notes);

    void updateEntity(NoteUpdateRequest request, @MappingTarget NoteEntity entity);


}
