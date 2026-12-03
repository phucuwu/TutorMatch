package com.example.tutormatch.repository;

import java.util.List;
import java.util.Optional;

import com.example.tutormatch.entity.ApprovalStatus;
import com.example.tutormatch.entity.TutorProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminTutorQueries extends Repository<TutorProfile, Long> {
    long countByApprovalStatus(ApprovalStatus status);

    @EntityGraph(attributePaths = "user")
    @Query("""
            select t from TutorProfile t
            where (:status is null or t.approvalStatus = :status)
            order by case when t.approvalStatus = :pending then 0 else 1 end, t.id desc
            """)
    List<TutorProfile> list(@Param("status") ApprovalStatus status, @Param("pending") ApprovalStatus pending);

    @EntityGraph(attributePaths = "user")
    Optional<TutorProfile> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TutorProfile t where t.id = :id")
    Optional<TutorProfile> findForReview(@Param("id") Long id);
}
