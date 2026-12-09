package ru.mentoring.practice.noteservice.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;

public interface NoteEventRepository extends MongoRepository<NoteEventDocument, String> {
}