package com.example.tutormatch.repository;

import com.example.tutormatch.entity.TutorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TutorAvailabilityRepository extends JpaRepository<TutorAvailability, Long> {
    List<TutorAvailability> findByTutorProfileIdOrderByDayOfWeekAscStartHourAsc(Long profileId);
}
