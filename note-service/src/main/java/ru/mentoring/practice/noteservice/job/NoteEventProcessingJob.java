package ru.mentoring.practice.noteservice.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.enums.NoteEventStatus;
import ru.mentoring.practice.noteservice.messaging.document.NoteEventDocument;
import ru.mentoring.practice.noteservice.repository.NoteEventRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class NoteEventProcessingJob {

    private final NoteEventRepository repository;

    @Value("${app.jobs.note-event-processing.batch-size}")
    private int batchSize;

    @Scheduled(fixedRateString = "${app.jobs.note-event-processing.fixed-rate}")
    public void processEvents() {
        List<NoteEventDocument> events = repository.claimNewEvents(batchSize);

        for (NoteEventDocument event : events) {
            event.setStatus(NoteEventStatus.PROCESSED);
            repository.save(event);
        }
    }
}