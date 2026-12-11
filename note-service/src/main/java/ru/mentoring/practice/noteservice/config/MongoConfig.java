package ru.mentoring.practice.noteservice.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;

@Configuration
public class MongoConfig {

    @Bean
    public ApplicationRunner createEventIndex(MongoTemplate mongoTemplate) {
        return args -> mongoTemplate.indexOps(NoteEventDocument.class)
                .createIndex(new Index().on("eventId", Sort.Direction.ASC).unique());
    }
}