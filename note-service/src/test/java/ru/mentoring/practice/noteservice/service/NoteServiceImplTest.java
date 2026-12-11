package ru.mentoring.practice.noteservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.mentoring.practice.noteservice.dto.NoteRequest;
import ru.mentoring.practice.noteservice.entity.NoteEntity;
import ru.mentoring.practice.noteservice.exception.NoteLimitExceededException;
import ru.mentoring.practice.noteservice.exception.NoteNotFoundException;
import ru.mentoring.practice.noteservice.mapper.NoteMapper;
import ru.mentoring.practice.noteservice.messaging.event.NoteEvent;
import ru.mentoring.practice.noteservice.messaging.producer.NoteEventProducer;
import ru.mentoring.practice.noteservice.metrics.NoteMetrics;
import ru.mentoring.practice.noteservice.property.NoteProperties;
import ru.mentoring.practice.noteservice.repository.NoteRepository;
import ru.mentoring.practice.noteservice.service.impl.NoteServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NoteServiceImplTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private NoteMapper noteMapper;

    @Mock
    private NoteProperties noteProperties;

    @Mock
    private NoteMetrics noteMetrics;

    @InjectMocks
    private NoteServiceImpl noteService;

    @Mock
    private NoteEventProducer noteEventProducer;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache authorStatsCache;

    private UUID noteId;
    private NoteEntity noteEntity;
    private NoteRequest noteRequest;

    @BeforeEach
    void setUp() {
        noteId = UUID.randomUUID();
        noteEntity = new NoteEntity();
        noteRequest = mock(NoteRequest.class);
    }

    @Test
    void findById_shouldReturnNote_whenNoteExists() {
        when(noteRepository.findById(noteId)).thenReturn(Optional.of(noteEntity));

        NoteEntity result = noteService.findById(noteId);

        assertThat(result).isSameAs(noteEntity);
        verify(noteRepository).findById(noteId);
    }

    @Test
    void findById_shouldThrowException_whenNoteDoesNotExist() {
        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteService.findById(noteId))
                .isInstanceOf(NoteNotFoundException.class)
                .hasMessage("note %s is not found", noteId);

        verify(noteRepository).findById(noteId);
    }

    @Test
    void save_shouldSaveNote_whenLimitIsNotReached() {
        when(noteProperties.maxCount()).thenReturn(10);
        when(noteRepository.count()).thenReturn(5L);
        when(noteMapper.toEntity(noteRequest)).thenReturn(noteEntity);
        when(noteRepository.save(noteEntity)).thenReturn(noteEntity);

        setUpAuthentication("danil");

        try {
            NoteEntity result = noteService.save(noteRequest);

            assertThat(result).isSameAs(noteEntity);
            assertThat(noteEntity.getAuthor()).isEqualTo("danil");

            verify(noteMapper).toEntity(noteRequest);
            verify(noteMetrics).incrementCreated();
            verify(noteRepository).save(noteEntity);
            verify(noteEventProducer).send(any(NoteEvent.class));
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void save_shouldThrowException_whenLimitIsReached() {
        when(noteProperties.maxCount()).thenReturn(5);
        when(noteRepository.count()).thenReturn(5L);

        assertThatThrownBy(() -> noteService.save(noteRequest))
                .isInstanceOf(NoteLimitExceededException.class)
                .hasMessage("Note limit exceeded");

        verify(noteMapper, never()).toEntity(any());
        verify(noteMetrics, never()).incrementCreated();
        verify(noteRepository, never()).save(any());
    }

    @Test
    void save_shouldSaveNote_whenLimitIsDisabled() {
        when(noteProperties.maxCount()).thenReturn(-1);
        when(noteMapper.toEntity(noteRequest)).thenReturn(noteEntity);
        when(noteRepository.save(noteEntity)).thenReturn(noteEntity);

        setUpAuthentication("danil");

        try {
            NoteEntity result = noteService.save(noteRequest);

            assertThat(result).isSameAs(noteEntity);
            assertThat(noteEntity.getAuthor()).isEqualTo("danil");

            verify(noteRepository, never()).count();
            verify(noteMetrics).incrementCreated();
            verify(noteEventProducer).send(any(NoteEvent.class));
            verify(noteRepository).save(noteEntity);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void deleteById_shouldDeleteNote_whenNoteExists() {
        UUID id = UUID.randomUUID();

        NoteEntity note = new NoteEntity();
        note.setId(id);
        note.setAuthor("danil");

        when(noteRepository.findById(id))
                .thenReturn(Optional.of(note));

        when(cacheManager.getCache("authorStats"))
                .thenReturn(authorStatsCache);

        setUpAuthentication("danil");

        try {
            noteService.deleteById(id);

            verify(noteRepository).findById(id);
            verify(noteRepository).deleteById(id);
            verify(cacheManager).getCache("authorStats");
            verify(authorStatsCache).evict("danil");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void deleteById_shouldThrowException_whenNoteDoesNotExist() {
        when(noteRepository.findById(noteId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> noteService.deleteById(noteId))
                .isInstanceOf(NoteNotFoundException.class)
                .hasMessage("note %s is not found", noteId);

        verify(noteRepository, never()).deleteById(any());
    }

    @Test
    void findAll_shouldReturnAllNotes() {
        List<NoteEntity> notes = List.of(noteEntity);
        when(noteRepository.findAll()).thenReturn(notes);

        List<NoteEntity> result = noteService.findAll();

        assertThat(result).isSameAs(notes);
        verify(noteRepository).findAll();
    }

    private void setUpAuthentication(String username) {
        var authentication = new UsernamePasswordAuthenticationToken(
                username,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}