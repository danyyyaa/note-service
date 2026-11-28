package ru.mentoring.practice.noteservice.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.property.NoteProperties;
import ru.mentoring.practice.noteservice.repository.NoteRepository;

@Component
@RequiredArgsConstructor
public class NotesHealthIndicator implements HealthIndicator {

    private final NoteRepository noteRepository;
    private final NoteProperties noteProperties;

    @Override
    public Health health() {
        long currentCount = noteRepository.count();
        int maxNotes = noteProperties.maxCount();

        if (currentCount >= maxNotes) {
            return Health.down()
                    .withDetail("reason", "Notes limit reached")
                    .withDetail("current", currentCount)
                    .withDetail("limit", maxNotes)
                    .build();
        }

        return Health.up()
                .withDetail("current", currentCount)
                .withDetail("limit", maxNotes)
                .build();
    }
}