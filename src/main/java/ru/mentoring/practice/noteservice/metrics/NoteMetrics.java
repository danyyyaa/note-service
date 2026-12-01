package ru.mentoring.practice.noteservice.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class NoteMetrics {

    private final Counter notesCreated;

    public NoteMetrics(MeterRegistry registry) {
        this.notesCreated = Counter.builder("notes.created")
                .description("Total number of created notes")
                .register(registry);
    }

    public void incrementCreated() {
        notesCreated.increment();
    }
}