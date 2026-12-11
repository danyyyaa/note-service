package ru.mentoring.practice.noteservice.repository;

import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;

import java.util.List;

public interface NoteEventRepositoryCustom {

    List<NoteEventDocument> claimNewEvents(int batchSize);
}