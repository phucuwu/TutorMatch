package com.example.tutormatch.classroom;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface Messages extends ClassroomRepository<ClassMessage> {
    long countByBookingIdAndFromTutorAndReadAtIsNull(long bookingId, boolean fromTutor);

    @Modifying
    @Query("""
            update ClassMessage m set m.readAt = :seenAt where m.booking.id = :room
            and m.fromTutor = :fromTutor and m.readAt is null and m.id <= :through
            """)
    int markRead(long room, boolean fromTutor, long through, LocalDateTime seenAt);

    List<ClassMessage> findByBookingIdOrderByIdAsc(long bookingId);
}
