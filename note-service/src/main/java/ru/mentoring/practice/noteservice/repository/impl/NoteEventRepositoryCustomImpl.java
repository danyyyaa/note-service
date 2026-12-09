package ru.mentoring.practice.noteservice.repository.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import ru.mentoring.practice.noteservice.enums.NoteEventStatus;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;
import ru.mentoring.practice.noteservice.repository.NoteEventRepositoryCustom;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class NoteEventRepositoryCustomImpl implements NoteEventRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    @Override
    public List<NoteEventDocument> claimNewEvents(int batchSize) {

        List<NoteEventDocument> events = new ArrayList<>();

        for (int i = 0; i < batchSize; i++) {

            Query query = new Query(Criteria.where("status").is(NoteEventStatus.NEW));

            query.with(Sort.by(Sort.Direction.ASC, "occurredAt"));

            Update update = new Update().set("status", NoteEventStatus.PROCESSING);

            NoteEventDocument event = mongoTemplate.findAndModify(
                    query,
                    update,
                    FindAndModifyOptions.options().returnNew(false),
                    NoteEventDocument.class
            );

            if (event == null) {
                break;
            }

            events.add(event);
        }

        return events;
    }
}