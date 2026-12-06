package ru.mentoring.practice.noteservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.mentoring.practice.noteservice.dto.NoteRevisionResponse;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.entity.NoteRevisionEntity;

@Mapper(componentModel = "spring")
public interface NoteRevisionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "note", source = "note")
    @Mapping(target = "oldTitle", source = "title")
    @Mapping(target = "oldText", source = "text")
    @Mapping(target = "changedAt", expression = "java(java.time.LocalDateTime.now())")
    NoteRevisionEntity toEntity(NoteEntity note);

    @Mapping(target = "noteId", source = "note.id")
    NoteRevisionResponse toResponse(NoteRevisionEntity revision);
}