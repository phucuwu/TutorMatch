package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface TutorProfileQueries extends Repository<TutorProfile, Long> {
    Optional<TutorProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<TutorProfile> findWithUserById(Long id);
}
