package com.example.tutormatch.classroom;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;

interface TutorReviews extends ClassroomRepository<TutorReview> {
    interface Rating {
        Long getTutorId();
        Double getAverage();
        Long getVotes();
    }

    @Query("""
            select r.booking.tutor.id as tutorId, avg(r.stars) as average, count(r) as votes
            from TutorReview r where r.booking.tutor.id in :ids and r.booking.student.enabled = true
            group by r.booking.tutor.id
            """)
    List<Rating> ratings(Collection<Long> ids);

    Optional<TutorReview> findByBookingId(long bookingId);

    @Query("""
            select r from TutorReview r where r.booking.tutor.id = :tutorId
            and r.booking.student.enabled = true order by r.id desc
            """)
    List<TutorReview> published(long tutorId);
}
