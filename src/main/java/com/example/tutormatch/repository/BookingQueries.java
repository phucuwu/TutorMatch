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
    /** Locking read, so it sees the latest committed acceptances even under REPEATABLE READ. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.tutor.id = :tutorId and b.status = :status and b.proposedStart = :start and b.id <> :id")
    List<BookingRequest> lockTutorBookingsAt(@Param("tutorId") Long tutorId, @Param("status") BookingStatus status,
                                             @Param("start") java.time.LocalDateTime start, @Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.student.id = :studentId and b.status = :status and b.proposedStart = :start and b.id <> :id")
    List<BookingRequest> lockStudentBookingsAt(@Param("studentId") Long studentId, @Param("status") BookingStatus status,
                                               @Param("start") java.time.LocalDateTime start, @Param("id") Long id);

    boolean existsByTutorIdAndStatusAndProposedStart(Long tutorId, BookingStatus status, java.time.LocalDateTime start);

    boolean existsByStudentIdAndTutorIdAndStatus(Long studentId, Long tutorId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BookingRequest b where b.id = :id")
    Optional<BookingRequest> lockById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"student", "tutor.user", "subject"})
    Optional<BookingRequest> findWithPeopleById(Long id);

    @Query("""
            select b.tutor.id as tutorId, avg(b.rating) as average, count(b.rating) as total
            from BookingRequest b where b.tutor.id in :tutorIds and b.rating is not null group by b.tutor.id
            """)
    List<RatingRow> ratingsFor(@Param("tutorIds") java.util.Collection<Long> tutorIds);

    @EntityGraph(attributePaths = {"student", "subject"})
    @Query("select b from BookingRequest b where b.tutor.id = :tutorId and b.rating is not null order by b.ratedAt desc, b.id desc")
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
