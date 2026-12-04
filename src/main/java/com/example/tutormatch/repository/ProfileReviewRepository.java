package com.example.tutormatch.repository;

import com.example.tutormatch.entity.ProfileReview;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProfileReviewRepository extends JpaRepository<ProfileReview, Long> {
    @EntityGraph(attributePaths = "reviewer")
    List<ProfileReview> findByTutorProfileIdOrderByDecidedAtDescIdDesc(Long profileId);

    /** Reviewed profiles from before history was recorded; their last decision lives only on the profile. */
    @org.springframework.data.jpa.repository.Query("""
            select t from TutorProfile t
            where t.reviewedAt is not null
              and t.approvalStatus <> com.example.tutormatch.entity.ApprovalStatus.PENDING
              and not exists (select r.id from ProfileReview r where r.tutorProfile = t)
            """)
    List<com.example.tutormatch.entity.TutorProfile> profilesMissingHistory();
}
