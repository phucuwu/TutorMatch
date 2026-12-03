package com.example.tutormatch.classroom;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface Messages extends ClassroomRepository<ClassMessage> {
    long countByBookingIdAndFromTutorAndReadAtIsNull(long bookingId, boolean fromTutor);

    @Query("""
            select m.booking.id as roomId, count(m) as total from ClassMessage m
            where m.booking.id in :rooms and m.fromTutor = :fromTutor and m.readAt is null group by m.booking.id
            """)
    List<RoomCount> unreadByRoom(List<Long> rooms, boolean fromTutor);

    @Modifying
    @Query("""
            update ClassMessage m set m.readAt = :seenAt where m.booking.id = :room
            and m.fromTutor = :fromTutor and m.readAt is null and m.id <= :through
            """)
    int markRead(long room, boolean fromTutor, long through, LocalDateTime seenAt);

    @Modifying
    @Query("""
            update ClassMessage m set m.readAt = :seenAt where m.booking.id = :room
            and m.fromTutor = :fromTutor and m.readAt is null and m.id in :ids
            """)
    int markSeen(long room, boolean fromTutor, List<Long> ids, LocalDateTime seenAt);

    List<ClassMessage> findByBookingIdOrderByIdAsc(long bookingId);
}
