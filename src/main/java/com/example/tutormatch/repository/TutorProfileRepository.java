package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {
}
