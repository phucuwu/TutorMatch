package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;

public interface TutorProfileQueries extends Repository<TutorProfile, Long> {
    // Queries using this predicate must name the TutorProfile alias t.
    String PUBLIC = "(t.approvalStatus = com.example.tutormatch.entity.ApprovalStatus.APPROVED and t.user.enabled = true)";

    @Query("select t from TutorProfile t join fetch t.user where t.id = :id and " + PUBLIC)
    Optional<TutorProfile> findPublicById(Long id);

    Optional<TutorProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<TutorProfile> findWithUserById(Long id);
}
