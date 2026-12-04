package com.example.tutormatch.service;

import com.example.tutormatch.entity.BookingRequest;
import com.example.tutormatch.repository.BookingQueries;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ratings come only from students who confirmed they attended an accepted trial. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RatingService {
    private final BookingQueries bookings;

    public Map<Long, Summary> summaries(Collection<Long> tutorIds) {
        if (tutorIds.isEmpty()) return Map.of();
        return bookings.ratingsFor(tutorIds).stream().collect(Collectors.toMap(
                BookingQueries.RatingRow::getTutorId,
                row -> new Summary(Math.round(row.getAverage() * 10) / 10.0, row.getTotal())));
    }

    public Summary summary(Long tutorId) {
        return summaries(List.of(tutorId)).getOrDefault(tutorId, Summary.NONE);
    }

    public List<BookingRequest> recentReviews(Long tutorId) {
        return bookings.reviewsFor(tutorId, PageRequest.of(0, 5));
    }

    public record Summary(double average, long count) {
        public static final Summary NONE = new Summary(0, 0);

        /** Number of filled stars, rounded to the nearest whole star. */
        public int stars() {
            return (int) Math.round(average);
        }
    }
}
