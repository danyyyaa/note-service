package ru.mentoring.practice.noteservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.mentoring.practice.noteservice.entity.NoteRevisionEntity;

import java.util.UUID;

@Repository
public interface NoteRevisionRepository extends JpaRepository<NoteRevisionEntity, UUID> {

    Page<NoteRevisionEntity> findAllByOrderByChangedAtDesc(Pageable pageable);
}