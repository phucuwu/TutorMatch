package com.example.tutormatch.classroom;

import java.util.List;

interface Messages extends ClassroomRepository<ClassMessage> {
    List<ClassMessage> findByBookingIdOrderByIdDesc(long bookingId);
}
