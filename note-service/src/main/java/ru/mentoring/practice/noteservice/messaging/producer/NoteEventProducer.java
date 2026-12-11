package ru.mentoring.practice.noteservice.messaging.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;

@Component
@RequiredArgsConstructor
public class NoteEventProducer {

    private static final String TOPIC = "note-events";

    private final KafkaTemplate<String, NoteEvent> kafkaTemplate;

    public void send(NoteEvent event) {
        kafkaTemplate.send(TOPIC, event.noteId().toString(), event);
    }
}
