package com.example.tutormatch.classroom;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;

interface TutorReviews extends ClassroomRepository<TutorReview> {
    Optional<TutorReview> findByBookingId(long bookingId);

    @Query("""
            select r from TutorReview r where r.booking.tutor.id = :tutorId
            and r.booking.student.enabled = true order by r.id desc
            """)
    List<TutorReview> published(long tutorId);
}
