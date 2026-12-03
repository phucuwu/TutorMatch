package com.example.tutormatch.repository;

import com.example.tutormatch.entity.Level;
import com.example.tutormatch.entity.TutorSubject;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;
import java.util.List;
import java.util.Optional;

public interface TutorSubjectQueries extends Repository<TutorSubject, Long> {
    @EntityGraph(attributePaths = "subject")
    List<TutorSubject> findByTutorProfileIdOrderBySubjectNameAscLevelAsc(Long tutorProfileId);

    @EntityGraph(attributePaths = "subject")
    Optional<TutorSubject> findByTutorProfileIdAndSubjectIdAndLevel(Long tutorProfileId, Long subjectId, Level level);

    void deleteByTutorProfileId(Long tutorProfileId);
}
