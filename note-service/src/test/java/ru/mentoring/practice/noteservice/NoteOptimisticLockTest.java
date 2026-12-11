package ru.mentoring.practice.noteservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.entity.NoteRevisionEntity;
import ru.mentoring.practice.noteservice.mapper.NoteRevisionMapper;
import ru.mentoring.practice.noteservice.repository.NoteRepository;
import ru.mentoring.practice.noteservice.repository.NoteRevisionRepository;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest
class NoteOptimisticLockTest extends AbstractIntegrationTest {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteRevisionRepository noteRevisionRepository;

    @Autowired
    private NoteRevisionMapper noteRevisionMapper;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    @Sql("/sql/cleanup.sql")
    void updateNote_whenConcurrentModification_shouldThrowOptimisticLockException()
            throws Exception {

        // Подготавливаем заметку
        NoteEntity note = new NoteEntity();
        note.setTitle("Original");
        note.setText("Original text");
        note.setAuthor("Danil");

        note = noteRepository.saveAndFlush(note);

        UUID noteId = note.getId();

        CountDownLatch bothLoaded = new CountDownLatch(2);
        CountDownLatch firstCommitted = new CountDownLatch(1);

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Поток 1
            Future<?> first = executor.submit(() ->
                    transactionTemplate.execute(status -> {
                        NoteEntity entity = noteRepository.findById(noteId)
                                .orElseThrow();

                        assertThat(entity.getVersion()).isZero();

                        bothLoaded.countDown();
                        await(bothLoaded);

                        NoteRevisionEntity revision =
                                noteRevisionMapper.toEntity(entity);

                        noteRevisionRepository.save(revision);

                        entity.setTitle("First update");

                        noteRepository.saveAndFlush(entity);

                        return null;
                    })
            );

            // Поток 2
            Future<?> second = executor.submit(() ->
                    transactionTemplate.execute(status -> {
                        NoteEntity entity = noteRepository.findById(noteId)
                                .orElseThrow();

                        assertThat(entity.getVersion()).isZero();

                        bothLoaded.countDown();
                        await(bothLoaded);

                        await(firstCommitted);

                        NoteRevisionEntity revision =
                                noteRevisionMapper.toEntity(entity);

                        noteRevisionRepository.save(revision);

                        entity.setTitle("Second update");

                        noteRepository.saveAndFlush(entity);

                        return null;
                    })
            );

            // Первый поток должен успешно завершить commit
            first.get();

            firstCommitted.countDown();

            // Второй поток должен завершиться ошибкой
            assertThatThrownBy(second::get)
                    .isInstanceOf(ExecutionException.class)
                    .hasCauseInstanceOf(
                            ObjectOptimisticLockingFailureException.class
                    );

        } finally {
            executor.shutdownNow();
        }

        // Проверяем итоговое состояние БД
        NoteEntity actual = noteRepository.findById(noteId)
                .orElseThrow();

        assertThat(actual.getTitle()).isEqualTo("First update");
        assertThat(actual.getVersion()).isEqualTo(1L);

        // Ревизия только от первого потока
        assertThat(noteRevisionRepository.count()).isEqualTo(1);
    }

    private void await(CountDownLatch latch) {
        try {
            assertThat(latch.await(10, TimeUnit.SECONDS)).isTrue();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}