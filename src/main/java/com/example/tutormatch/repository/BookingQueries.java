package com.example.tutormatch.repository;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.entity.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingQueries extends Repository<BookingRequest, Long> {
    @Query("""
            select count(b) from BookingRequest b
            where (b.student.id in :participants or b.tutor.user.id in :participants)
            and b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED
            and b.proposedStart > :startAfter and b.proposedStart < :end
            """)
    long countOverlappingTrials(List<Long> participants, LocalDateTime startAfter, LocalDateTime end);

    boolean existsByTutorIdAndStatusAndProposedStart(Long tutorId, BookingStatus status, LocalDateTime start);

    boolean existsByStudentIdAndTutorIdAndStatus(Long studentId, Long tutorId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.id = :id")
    Optional<BookingRequest> lockById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    Optional<BookingRequest> findWithPeopleById(Long id);

    @Query("""
            select b.tutor.id as tutorId, avg(b.rating) as average, count(b.rating) as total
            from BookingRequest b where b.tutor.id in :tutorIds and b.rating is not null and b.student.enabled = true
            group by b.tutor.id
            """)
    List<RatingRow> ratingsFor(@Param("tutorIds") java.util.Collection<Long> tutorIds);

    @EntityGraph(attributePaths = {"student", "subject"})
    @Query("""
            select b from BookingRequest b where b.tutor.id = :tutorId and b.rating is not null and b.student.enabled = true
            order by b.ratedAt desc, b.id desc
            """)
    List<BookingRequest> reviewsFor(@Param("tutorId") Long tutorId, org.springframework.data.domain.Pageable page);

    interface RatingRow {
        Long getTutorId();
        Double getAverage();
        Long getTotal();
    }

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    List<BookingRequest> findByTutorUserIdOrderByCreatedAtDesc(Long tutorUserId);
}
