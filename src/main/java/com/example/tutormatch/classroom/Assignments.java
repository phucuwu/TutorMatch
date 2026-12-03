package com.example.tutormatch.classroom;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

interface Assignments extends ClassroomRepository<Homework> {
    long countByBookingIdAndSubmissionIsNull(long room);
    long countByBookingIdAndSubmissionIsNotNullAndFeedbackIsNull(long room);

    @Query("""
            select h from Homework h join fetch h.booking b join fetch b.subject where
            (b.student.email = :email or b.tutor.user.email = :email)
            and b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED
            and h.dueDate between :start and :endDate order by h.dueDate, h.id
            """)
    List<Homework> dueBetween(String email, LocalDate start, LocalDate endDate);

    List<Homework> findByBookingIdOrderByDueDateAscIdAsc(long bookingId);

    @Query("""
            select h from Homework h join fetch h.booking b join fetch b.subject join fetch b.student
            join fetch b.tutor t join fetch t.user where b.status = com.example.tutormatch.entity.BookingStatus.ACCEPTED
            and ((b.student.email = :email and h.submission is null)
            or (t.user.email = :email and h.submission is not null and h.feedback is null))
            order by h.dueDate, h.id
            """)
    List<Homework> awaitingAction(String email);
}
