package com.example.tutormatch.classroom;

import java.util.List;

interface Flashcards extends ClassroomRepository<Flashcard> {
    List<Flashcard> findByBookingIdOrderByDueDateAscIdAsc(long bookingId);
}
