package com.example.tutormatch.repository;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface BookingQueries extends Repository<BookingRequest, Long> {
    boolean existsByStudentIdAndTutorIdAndStatus(Long studentId, Long tutorId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.id = :id")
    Optional<BookingRequest> lockById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByTutorUserIdOrderByCreatedAtDesc(Long tutorUserId);
}
