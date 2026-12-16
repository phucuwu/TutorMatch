package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TutorSubject;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.util.List;
import java.util.Optional;

public interface TutorSubjectQueries extends Repository<TutorSubject, Long> {
    // Older databases can contain PRIMARY and UNIVERSITY, which Level no longer maps.
    String SUPPORTED = "pair.level in (SECONDARY, HIGH_SCHOOL)";

    @Query("select pair from TutorSubject pair where pair.tutorProfile.id = :tutorProfileId and "
            + SUPPORTED + " order by pair.subject.name, pair.level")
    @EntityGraph(attributePaths = "subject")
    List<TutorSubject> findByTutorProfileIdOrderBySubjectNameAscLevelAsc(Long tutorProfileId);

    @EntityGraph(attributePaths = "subject")
    Optional<TutorSubject> findByTutorProfileIdAndSubjectIdAndLevel(Long tutorProfileId, Long subjectId, Level level);

    @Modifying
    @Query("delete from TutorSubject pair where pair.tutorProfile.id = :tutorProfileId and " + SUPPORTED)
    void deleteByTutorProfileId(Long tutorProfileId);
}
