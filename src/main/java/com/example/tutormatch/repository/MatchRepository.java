package com.example.tutormatch.repository;

import java.util.Set;
import com.example.tutormatch.entity.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.math.BigDecimal;
import java.util.List;

public interface MatchRepository extends Repository<TutorSubject, Long> {
    String MATCH_FILTERS = """
        where (:subjectId is null or pair.subject.id = :subjectId) and (:level is null or pair.level = :level)
          and (:minRate is null or t.hourlyRate >= :minRate)
          and (:maxRate is null or t.hourlyRate <= :maxRate)
          and (:mode is null or t.teachingMode = :mode or t.teachingMode = com.example.tutormatch.entity.TeachingMode.BOTH)
          and (:district is null or lower(t.district) = lower(:district))
        """ + " and " + TutorSubjectQueries.SUPPORTED + " and " + TutorProfileQueries.PUBLIC;

    @Query("select distinct t from TutorSubject pair join pair.tutorProfile t join fetch t.user "
            + MATCH_FILTERS + " order by t.hourlyRate, t.id")
    List<TutorProfile> search(Long subjectId, Level level, BigDecimal minRate, BigDecimal maxRate, TeachingMode mode, String district);

    @Query("select count(distinct t.id) from TutorSubject pair join pair.tutorProfile t " + MATCH_FILTERS)
    long countMatches(Long subjectId, Level level, BigDecimal minRate, BigDecimal maxRate, TeachingMode mode, String district);

    @Query("""
        select t from User s join s.savedTutors t join fetch t.user
        where s.email = :email
        """ + " and " + TutorProfileQueries.PUBLIC + " order by t.hourlyRate, t.id")
    List<TutorProfile> savedProfiles(String email);

    @Query("""
        select t.id from User s join s.savedTutors t where s.email = :email
        """ + " and not " + TutorProfileQueries.PUBLIC)
    Set<Long> unavailableIds(String email);

    @Query("select t.id from User s join s.savedTutors t where s.email = :email")
    Set<Long> savedIds(String email);

    @Query("select count(t) > 0 from User s join s.savedTutors t where s.email = :email and t.id = :id")
    boolean isSaved(String email, Long id);

    @Query("select pair from TutorSubject pair join fetch pair.subject where pair.tutorProfile in :profiles and "
            + TutorSubjectQueries.SUPPORTED + " order by pair.subject.name, pair.level")
    List<TutorSubject> subjectsFor(List<TutorProfile> profiles);
}
