package ru.mentoring.practice.noteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;

import java.util.UUID;

public interface NoteEventRepository extends
        MongoRepository<NoteEventDocument, UUID>,
        NoteEventRepositoryCustom {
}