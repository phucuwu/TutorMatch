package com.example.tutormatch.classroom;

import java.time.LocalDate;
import java.util.List;

interface Flashcards extends ClassroomRepository<Flashcard> {
    long countByBookingIdAndDueDateLessThanEqual(long room, LocalDate date);

    List<Flashcard> findByBookingIdOrderByDueDateAscIdAsc(long bookingId);
}
