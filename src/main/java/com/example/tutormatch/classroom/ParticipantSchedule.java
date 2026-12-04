package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.repository.BookingQueries;
import com.example.tutormatch.repository.TutorAccountQueries;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ParticipantSchedule {
    private final TutorAccountQueries accounts;
    private final BookingQueries bookings;
    private final Lessons lessons;

    // Both scheduling paths lock the booking first, then the tutor and student accounts in that order.
    public void lockParticipants(BookingRequest booking) {
        accounts.lockById(booking.getTutor().getUser().getId());
        accounts.lockById(booking.getStudent().getId());
    }

    public boolean overlaps(List<Long> participants, LocalDateTime start, LocalDateTime end) {
        // Subtract the trial duration so the query can compare stored start times directly.
        return bookings.countOverlappingTrials(participants, start.minusHours(BookingRequest.TRIAL_HOURS), end) > 0
                || lessons.overlaps(participants, start, end) > 0;
    }
}
