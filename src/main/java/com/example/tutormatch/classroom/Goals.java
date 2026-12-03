package com.example.tutormatch.classroom;

import java.util.List;

interface Goals extends ClassroomRepository<LearningGoal> {
    List<LearningGoal> findByBookingIdOrderById(long bookingId);
}
