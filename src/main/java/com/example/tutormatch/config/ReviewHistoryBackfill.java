package com.example.tutormatch.config;

import com.example.tutormatch.entity.ProfileReview;
import com.example.tutormatch.repository.ProfileReviewRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Databases created before review history existed keep the last decision only on the profile. Copy it into
 * the history once so a tutor's next resubmission, which clears those fields, does not erase the feedback.
 */
@Component
@Order(10)
public class ReviewHistoryBackfill implements ApplicationRunner {
    private final ProfileReviewRepository reviews;

    public ReviewHistoryBackfill(ProfileReviewRepository reviews) {
        this.reviews = reviews;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (var profile : reviews.profilesMissingHistory()) {
            ProfileReview entry = new ProfileReview();
            entry.setTutorProfile(profile);
            entry.setDecision(profile.getApprovalStatus());
            entry.setReason(profile.getRejectionReason());
            entry.setDecidedAt(profile.getReviewedAt());
            reviews.save(entry);
        }
    }
}
