package com.example.tutormatch.classroom;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

interface Lessons extends ClassroomRepository<Lesson> {
    List<Lesson> findByBookingIdOrderByStartsAt(long bookingId);

    @Query("""
            select l from Lesson l join fetch l.booking b join fetch b.student join fetch b.tutor t
            join fetch t.user join fetch b.subject where (b.student.email = :email or t.user.email = :email)
            and b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED and l.endsAt > :now
            order by l.startsAt, l.id
            """)
    List<Lesson> upcoming(String email, LocalDateTime now);

    @Query("""
            select count(l) from Lesson l where (l.booking.student.id in :participants or l.booking.tutor.user.id in :participants)
            and l.booking.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED
            and l.startsAt < :end and l.endsAt > :start
            """)
    long overlaps(List<Long> participants, LocalDateTime start, LocalDateTime end);
    long countByBookingIdAndCompletedTrue(long bookingId);
    @Query("""
            select l from Lesson l join fetch l.booking b join fetch b.subject where
            (b.student.email = :email or b.tutor.user.email = :email)
            and b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED
            and l.startsAt < :end and l.endsAt > :start order by l.startsAt, l.id
            """)
    List<Lesson> between(String email, LocalDateTime start, LocalDateTime end);

    boolean existsByBookingStudentIdAndBookingTutorIdAndCompletedTrue(long studentId, long tutorId);
}
