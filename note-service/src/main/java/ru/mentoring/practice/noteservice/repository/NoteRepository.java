package ru.mentoring.practice.noteservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.mentoring.practice.noteservice.dto.NoteStatsResponse;
import ru.mentoring.practice.noteservice.entity.NoteEntity;

import java.util.UUID;

@Repository
public interface NoteRepository extends JpaRepository<NoteEntity, UUID> {

    @Query("""
        SELECT new ru.mentoring.practice.noteservice.dto.NoteStatsResponse(
            COUNT(n),
            MAX(n.createdAt)
        )
        FROM NoteEntity n
        WHERE n.author = :author
        """)
    NoteStatsResponse getStatsByAuthor(@Param("author") String author);
}