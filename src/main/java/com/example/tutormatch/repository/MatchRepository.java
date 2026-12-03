package com.example.tutormatch.repository;

import com.example.tutormatch.entity.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.math.BigDecimal;
import java.util.List;

public interface MatchRepository extends Repository<TutorSubject, Long> {
    @Query("""
        select distinct t from TutorSubject pair join pair.tutorProfile t join fetch t.user
        where (:subjectId is null or pair.subject.id = :subjectId) and (:level is null or pair.level = :level)
          and t.approvalStatus = com.example.tutormatch.entity.ApprovalStatus.APPROVED
          and t.user.enabled = true
          and (:minRate is null or t.hourlyRate >= :minRate)
          and (:maxRate is null or t.hourlyRate <= :maxRate)
          and (:mode is null or t.teachingMode = :mode or t.teachingMode = com.example.tutormatch.entity.TeachingMode.BOTH)
          and (:city is null or lower(t.city) = lower(:city))
        order by t.hourlyRate, t.id
        """)
    List<TutorProfile> search(Long subjectId, Level level, BigDecimal minRate, BigDecimal maxRate, TeachingMode mode, String city);

    @Query("select p from TutorSubject p join fetch p.subject where p.tutorProfile in :profiles order by p.subject.name, p.level")
    List<TutorSubject> subjectsFor(List<TutorProfile> profiles);
}
