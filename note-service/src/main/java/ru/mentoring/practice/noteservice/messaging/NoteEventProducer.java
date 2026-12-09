package ru.mentoring.practice.noteservice.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NoteEventProducer {

    private static final String TOPIC = "note-events";

    private final KafkaTemplate<String, NoteEvent> kafkaTemplate;

    public void send(NoteEvent event) {
        kafkaTemplate.send(TOPIC, event.noteId().toString(), event);
    }
}
