package com.example.tutormatch.classroom;

import java.time.LocalDate;
import java.util.List;

interface Flashcards extends ClassroomRepository<Flashcard> {
    @org.springframework.data.jpa.repository.Query("""
            select c.booking.id as roomId, count(c) as total from Flashcard c
            where c.booking.id in :rooms and c.dueDate <= :day group by c.booking.id
            """)
    List<RoomCount> dueByRoom(List<Long> rooms, LocalDate day);

    long countByBookingIdAndDueDateLessThanEqual(long room, LocalDate date);

    List<Flashcard> findByBookingIdOrderByDueDateAscIdAsc(long bookingId);
}
