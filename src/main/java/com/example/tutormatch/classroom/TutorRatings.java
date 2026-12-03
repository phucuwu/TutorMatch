package com.example.tutormatch.classroom;

import com.example.tutormatch.entity.TutorProfile;
import java.util.Collection;
import java.util.Map;

public interface TutorRatings {
    record Rating(double average, long votes) {
        // Two neutral three-star votes temper the effect of a very small sample.
        public double weightedScore() { return (average * votes + 6.0) / (votes + 2.0); }
    }

    Map<Long, Rating> ratings(Collection<TutorProfile> tutors);
}
